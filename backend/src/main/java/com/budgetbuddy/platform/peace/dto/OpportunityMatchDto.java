package com.budgetbuddy.platform.peace.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OpportunityMatchDto {
    private Long id;
    private String category;
    private String title;
    private String description;
    private String whyItMatches;
    private BigDecimal requiredCapital;
    private String requiredSkills;
    private Integer learningCurveWeeks;
    private Integer timeToFirstRevenueWeeks;
    private BigDecimal dailyHoursRequired;
    private BigDecimal minMonthlyRevenue;
    private BigDecimal maxMonthlyRevenue;
    private BigDecimal operatingExpenses;
    private BigDecimal estimatedMinMonthlyProfit;
    private BigDecimal estimatedMaxMonthlyProfit;
    private String marketCompetition;
    private String locationType;
    private String riskLevel;
    private String evidenceSources;
    private String evidenceType; // GENERAL_IDEA, ESTIMATED_MODEL, SOURCED_INFO, VERIFIED_VACANCY
    private String evidenceDisclaimer;
    private BigDecimal confidenceScore;

    // Personalized matching fields
    private Integer suitabilityScore;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private String matchExplanation;
    private String locationSuitability;
}
