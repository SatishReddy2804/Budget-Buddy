package com.budgetbuddy.platform.peace.service;

import com.budgetbuddy.platform.common.exception.ResourceNotFoundException;
import com.budgetbuddy.platform.peace.dto.OpportunityMatchDto;
import com.budgetbuddy.platform.peace.model.Opportunity;
import com.budgetbuddy.platform.peace.repository.OpportunityRepository;
import com.budgetbuddy.platform.user.model.FinancialProfile;
import com.budgetbuddy.platform.user.model.User;
import com.budgetbuddy.platform.user.model.UserProfile;
import com.budgetbuddy.platform.user.repository.FinancialProfileRepository;
import com.budgetbuddy.platform.user.repository.UserProfileRepository;
import com.budgetbuddy.platform.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OpportunityService {

    private static final String EVIDENCE_DISCLAIMER =
            "Illustrative income model based on general market ranges, not a verified live job vacancy or guaranteed earnings.";

    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final FinancialProfileRepository financialProfileRepository;

    @Transactional(readOnly = true)
    public List<Opportunity> getAllOpportunities() {
        return opportunityRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Opportunity getOpportunityById(Long id) {
        return opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<Opportunity> filterOpportunities(String category, BigDecimal maxCapital, BigDecimal maxDailyHours, String riskLevel) {
        return opportunityRepository.filterOpportunities(category, maxCapital, maxDailyHours, riskLevel);
    }

    @Transactional(readOnly = true)
    public List<OpportunityMatchDto> getPersonalizedOpportunities(
            Long userId, String category, BigDecimal maxCapital, BigDecimal maxDailyHours, String riskLevel) {

        List<Opportunity> filtered = opportunityRepository.filterOpportunities(category, maxCapital, maxDailyHours, riskLevel);

        UserProfile profile = null;
        FinancialProfile finProfile = null;
        if (userId != null) {
            User user = userRepository.findById(userId).orElse(null);
            if (user != null) {
                profile = userProfileRepository.findByUser(user).orElse(null);
                finProfile = financialProfileRepository.findByUser(user).orElse(null);
            }
        }

        final UserProfile userProfile = profile;
        final FinancialProfile userFin = finProfile;

        return filtered.stream()
                .map(opp -> scoreAndMap(opp, userProfile, userFin))
                .sorted(Comparator.comparingInt(OpportunityMatchDto::getSuitabilityScore).reversed())
                .toList();
    }

    private OpportunityMatchDto scoreAndMap(Opportunity opp, UserProfile profile, FinancialProfile fin) {
        int score = 50; // Base score
        List<String> matchedSkills = new ArrayList<>();
        List<String> missingSkills = new ArrayList<>();
        List<String> reasons = new ArrayList<>();

        List<String> requiredList = parseSkills(opp.getRequiredSkills());
        List<String> userSkills = profile != null ? parseSkills(profile.getPrimarySkills()) : List.of();
        List<String> learningInterests = profile != null ? parseSkills(profile.getSkillsToLearn()) : List.of();

        for (String req : requiredList) {
            String reqLower = req.toLowerCase();
            boolean hasSkill = userSkills.stream().anyMatch(u -> reqLower.contains(u.toLowerCase()) || u.toLowerCase().contains(reqLower));
            if (hasSkill) {
                matchedSkills.add(req);
            } else {
                missingSkills.add(req);
            }
        }

        if (!requiredList.isEmpty()) {
            double skillRatio = (double) matchedSkills.size() / requiredList.size();
            score += (int) Math.round(skillRatio * 25.0);
            if (!matchedSkills.isEmpty()) {
                reasons.add("Matches your existing skills: " + String.join(", ", matchedSkills));
            }
        }

        // Interest alignment
        boolean wantsToLearn = learningInterests.stream().anyMatch(l ->
                (opp.getRequiredSkills() != null && opp.getRequiredSkills().toLowerCase().contains(l.toLowerCase())) ||
                opp.getTitle().toLowerCase().contains(l.toLowerCase()));
        if (wantsToLearn) {
            score += 5;
            reasons.add("Aligns with skills you want to learn");
        }

        // Time availability check
        if (profile != null && profile.getDailyAvailableHours() != null) {
            if (profile.getDailyAvailableHours().compareTo(opp.getDailyHoursRequired()) >= 0) {
                score += 10;
                reasons.add("Fits your " + profile.getDailyAvailableHours() + " hrs/day schedule");
            } else {
                score -= 10;
                reasons.add("Requires " + opp.getDailyHoursRequired() + " hrs/day (above your current " + profile.getDailyAvailableHours() + " hrs/day)");
            }
        }

        // Capital affordability check
        if (fin != null && fin.getCurrentSavings() != null) {
            if (fin.getCurrentSavings().compareTo(opp.getRequiredCapital()) >= 0) {
                score += 10;
            } else {
                score -= 15;
                reasons.add("Initial capital (₹" + opp.getRequiredCapital() + ") exceeds current savings");
            }
        }

        // Work type & location suitability
        String locationSuitability = "Suitable for " + opp.getLocationType() + " work";
        if (profile != null && profile.getPreferredWorkType() != null) {
            if (profile.getPreferredWorkType().equalsIgnoreCase(opp.getLocationType()) || "REMOTE".equalsIgnoreCase(opp.getLocationType())) {
                score += 5;
                locationSuitability = "Strong fit for your " + profile.getPreferredWorkType() + " preference";
            } else if ("ONSITE".equalsIgnoreCase(opp.getLocationType()) && !profile.isWillingToRelocate()) {
                score -= 5;
                locationSuitability = "Onsite in " + (profile.getCurrentCity() != null ? profile.getCurrentCity() : "your local area");
            }
        }

        // Risk tolerance check
        if (profile != null && profile.getRiskTolerance() != null) {
            if ("CONSERVATIVE".equalsIgnoreCase(profile.getRiskTolerance()) && "HIGH".equalsIgnoreCase(opp.getRiskLevel())) {
                score -= 10;
            }
        }

        score = Math.max(10, Math.min(98, score));
        String explanation = reasons.isEmpty()
                ? (opp.getWhyItMatches() != null ? opp.getWhyItMatches() : "Evaluated against your profile.")
                : String.join(". ", reasons) + ".";

        BigDecimal opEx = opp.getOperatingExpenses() != null ? opp.getOperatingExpenses() : BigDecimal.ZERO;
        BigDecimal minProfit = opp.getMinMonthlyRevenue().subtract(opEx).max(BigDecimal.ZERO);
        BigDecimal maxProfit = opp.getMaxMonthlyRevenue().subtract(opEx).max(BigDecimal.ZERO);

        return OpportunityMatchDto.builder()
                .id(opp.getId())
                .category(opp.getCategory())
                .title(opp.getTitle())
                .description(opp.getDescription())
                .whyItMatches(opp.getWhyItMatches())
                .requiredCapital(opp.getRequiredCapital())
                .requiredSkills(opp.getRequiredSkills())
                .learningCurveWeeks(opp.getLearningCurveWeeks())
                .timeToFirstRevenueWeeks(opp.getTimeToFirstRevenueWeeks())
                .dailyHoursRequired(opp.getDailyHoursRequired())
                .minMonthlyRevenue(opp.getMinMonthlyRevenue())
                .maxMonthlyRevenue(opp.getMaxMonthlyRevenue())
                .operatingExpenses(opEx)
                .estimatedMinMonthlyProfit(minProfit)
                .estimatedMaxMonthlyProfit(maxProfit)
                .marketCompetition(opp.getMarketCompetition())
                .locationType(opp.getLocationType())
                .riskLevel(opp.getRiskLevel())
                .evidenceSources(opp.getEvidenceSources())
                .evidenceType("ESTIMATED_MODEL")
                .evidenceDisclaimer(EVIDENCE_DISCLAIMER)
                .confidenceScore(opp.getConfidenceScore())
                .suitabilityScore(score)
                .matchedSkills(matchedSkills)
                .missingSkills(missingSkills)
                .matchExplanation(explanation)
                .locationSuitability(locationSuitability)
                .build();
    }

    private List<String> parseSkills(String raw) {
        if (raw == null || raw.isBlank()) return List.of();
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toList();
    }
}
