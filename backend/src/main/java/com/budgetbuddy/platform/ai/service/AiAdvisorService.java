package com.budgetbuddy.platform.ai.service;

import com.budgetbuddy.platform.ai.dto.AiInsightResponse;
import com.budgetbuddy.platform.expense.dto.BudgetDto;
import com.budgetbuddy.platform.expense.dto.SpendingSummaryDto;
import com.budgetbuddy.platform.expense.service.BudgetService;
import com.budgetbuddy.platform.expense.service.ReportService;
import com.budgetbuddy.platform.user.dto.FinancialProfileDto;
import com.budgetbuddy.platform.user.service.UserService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AiAdvisorService {

    private static final Logger log = LoggerFactory.getLogger(AiAdvisorService.class);
    public static final String DISCLAIMER = "Educational insights only. Not financial, investment, tax, legal, or medical advice. " +
            "No specific securities, crypto, or loans are recommended, and no income or returns are guaranteed.";

    private final ReportService reportService;
    private final BudgetService budgetService;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    @Value("${application.ai.provider:fallback}")
    private String aiProvider;

    @Value("${application.ai.api-key:}")
    private String apiKey;

    @Value("${application.ai.model:gpt-4o-mini}")
    private String aiModel;

    @Value("${application.ai.base-url:https://api.openai.com/v1/chat/completions}")
    private String aiBaseUrl;

    public AiInsightResponse getFinancialInsights(Long userId) {
        SpendingSummaryDto summary = reportService.getSpendingSummary(userId, 3);
        FinancialProfileDto finProfile = userService.getFinancialProfile(userId);
        LocalDate now = LocalDate.now();
        List<BudgetDto> currentBudgets = budgetService.getBudgetsForMonth(userId, now.getMonthValue(), now.getYear());

        List<String> observations = new ArrayList<>();
        List<String> actions = new ArrayList<>();

        if (summary.getTotalExpenses().compareTo(BigDecimal.ZERO) == 0 && summary.getTotalIncome().compareTo(BigDecimal.ZERO) == 0) {
            observations.add("No transactions recorded in the past 90 days. Start by adding transactions or scanning a receipt.");
            actions.add("Record your first expense or income entry to unlock personalized spending analysis.");
        } else {
            if (summary.getSavingsRate().compareTo(new BigDecimal("20.0")) >= 0) {
                observations.add(String.format("Healthy savings rate of %s%% recorded across the analyzed period.", summary.getSavingsRate()));
                actions.add("Direct surplus savings into liquid emergency reserves before committing to longer-term targets.");
            } else if (summary.getSavingsRate().compareTo(BigDecimal.ZERO) > 0) {
                observations.add(String.format("Current savings rate is %s%%. Modest lifestyle adjustments can push this beyond 20%%.", summary.getSavingsRate()));
                actions.add("Audit discretionary spending in top categories to trim non-essential leaks by 5-10%.");
            } else {
                observations.add("Expenses currently equal or exceed income in recent months.");
                actions.add("Focus on capping variable expenses and executing your PEACE income-growth tasks.");
            }

            if (!summary.getCategoryBreakdown().isEmpty()) {
                SpendingSummaryDto.CategorySpend topCat = summary.getCategoryBreakdown().get(0);
                observations.add(String.format("Largest spending category is '%s' accounting for %s%% (₹%s) of total expenditures.",
                        topCat.getCategoryName(), topCat.getPercentage(), topCat.getTotalAmount().setScale(0, RoundingMode.HALF_UP)));
                actions.add(String.format("Set or tighten a monthly budget envelope for %s.", topCat.getCategoryName()));
            }

            if (!summary.getTopMerchants().isEmpty()) {
                SpendingSummaryDto.MerchantSpend topMerch = summary.getTopMerchants().get(0);
                observations.add(String.format("Frequent merchant concentration: ₹%s spent at '%s' across %d transactions.",
                        topMerch.getAmount().setScale(0, RoundingMode.HALF_UP), topMerch.getMerchant(), topMerch.getTransactionCount()));
            }
        }

        long overBudgetCount = currentBudgets.stream().filter(BudgetDto::isOverBudget).count();
        if (overBudgetCount > 0) {
            observations.add(String.format("%d budget envelope(s) are currently over budget this month.", overBudgetCount));
            actions.add("Review over-budget categories in Budget Manager and pause non-essential purchases.");
        }

        if (finProfile != null) {
            if (finProfile.getMonthlyEssentialExpenses() != null && finProfile.getMonthlyEssentialExpenses().compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal runway = finProfile.getCurrentSavings().divide(finProfile.getMonthlyEssentialExpenses(), 1, RoundingMode.HALF_UP);
                if (runway.compareTo(new BigDecimal("6.0")) < 0) {
                    observations.add(String.format("Current emergency runway is %s months (below the 6-month safety benchmark).", runway));
                    actions.add(String.format("Build your emergency reserve toward ₹%s.",
                            finProfile.getMonthlyEssentialExpenses().multiply(new BigDecimal("6")).setScale(0, RoundingMode.HALF_UP)));
                }
            }
            if (finProfile.getExistingDebts() != null && finProfile.getExistingDebts().compareTo(BigDecimal.ZERO) > 0) {
                observations.add(String.format("Tracked debt obligations total ₹%s.",
                        finProfile.getExistingDebts().setScale(0, RoundingMode.HALF_UP)));
            }
        }

        String providerMode = "DETERMINISTIC_ANALYSIS";
        String aiSummary = String.format("Deterministic analysis derived from %d recent transactions and your verified financial profile.",
                summary.getRecentTransactions().size());

        boolean liveConfigured = apiKey != null && !apiKey.isBlank() && !"fallback".equalsIgnoreCase(aiProvider);
        if (liveConfigured) {
            String liveExplanation = tryLiveAiSummary(summary, finProfile, currentBudgets);
            if (liveExplanation != null && !liveExplanation.isBlank()) {
                providerMode = "LIVE_AI (" + aiProvider.toUpperCase() + ")";
                aiSummary = liveExplanation;
            } else {
                providerMode = "AI_UNAVAILABLE_FALLBACK";
                aiSummary += " (Live AI provider was unreachable; showing deterministic analysis.)";
            }
        }

        return AiInsightResponse.builder()
                .title("Financial Insights & Spending Analysis")
                .summary(aiSummary)
                .observations(observations)
                .recommendedActions(actions)
                .educationalDisclaimer(DISCLAIMER)
                .providerMode(providerMode)
                .build();
    }

    public AiInsightResponse getCareerTaskAdvice(Long userId, String taskTitle, String category) {
        List<String> observations = new ArrayList<>();
        List<String> actions = new ArrayList<>();

        observations.add("Task aligned with your PEACE structured career advancement roadmap.");
        observations.add("Consistent daily execution builds compound career leverage and measurable proof of work.");

        actions.add("Dedicate focused, uninterrupted time using structured time-blocking.");
        actions.add("Document tangible proof upon completion (notes, repository commit, or sent outreach).");
        actions.add("If delayed due to health or family emergency, use the safe postponement feature rather than skipping.");

        return AiInsightResponse.builder()
                .title("PEACE Execution Guidance: " + taskTitle)
                .summary("Deterministic execution guidance tailored to your daily task.")
                .observations(observations)
                .recommendedActions(actions)
                .educationalDisclaimer(DISCLAIMER)
                .providerMode("DETERMINISTIC_ANALYSIS")
                .build();
    }

    private String tryLiveAiSummary(SpendingSummaryDto summary, FinancialProfileDto fin, List<BudgetDto> budgets) {
        try {
            String prompt = String.format(
                    "You are a concise educational personal finance assistant. Based ONLY on these verified backend metrics: " +
                    "90-day Income=₹%s, Expenses=₹%s, NetSavings=₹%s, SavingsRate=%s%%, OverBudgetCategories=%d, " +
                    "CurrentSavings=₹%s, EssentialExpenses=₹%s. " +
                    "Write a 2-sentence educational summary. Never invent transactions, never guarantee returns or income, and never give regulated investment/tax/legal advice.",
                    summary.getTotalIncome(), summary.getTotalExpenses(), summary.getNetSavings(), summary.getSavingsRate(),
                    budgets.stream().filter(BudgetDto::isOverBudget).count(),
                    fin != null ? fin.getCurrentSavings() : "unknown",
                    fin != null ? fin.getMonthlyEssentialExpenses() : "unknown"
            );

            Map<String, Object> bodyMap = Map.of(
                    "model", aiModel,
                    "max_tokens", 180,
                    "temperature", 0.3,
                    "messages", List.of(
                            Map.of("role", "system", "content", "You provide strictly educational, non-advisory personal finance summaries."),
                            Map.of("role", "user", "content", prompt)
                    )
            );

            String requestBody = objectMapper.writeValueAsString(bodyMap);
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(aiBaseUrl))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey.trim())
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                JsonNode root = objectMapper.readTree(response.body());
                JsonNode content = root.path("choices").path(0).path("message").path("content");
                if (!content.isMissingNode() && !content.asText().isBlank()) {
                    return content.asText().trim();
                }
            } else {
                log.warn("AI provider returned non-2xx status: {}", response.statusCode());
            }
        } catch (Exception ex) {
            log.warn("Live AI summary request failed, falling back to deterministic engine: {}", ex.getMessage());
        }
        return null;
    }
}
