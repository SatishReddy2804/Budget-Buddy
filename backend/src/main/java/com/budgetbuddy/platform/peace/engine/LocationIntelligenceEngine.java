package com.budgetbuddy.platform.peace.engine;

import com.budgetbuddy.platform.peace.dto.LocationComparisonDto;
import com.budgetbuddy.platform.user.dto.FinancialProfileDto;
import com.budgetbuddy.platform.user.dto.UserProfileDto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
public class LocationIntelligenceEngine {

    private static final String METHODOLOGY_NOTE =
            "Net Monthly Savings = Estimated Monthly Income - (Monthly Rent + Food + Transport + Utilities + Other Living Costs + Estimated Debt Allowance). " +
            "All figures are illustrative model estimates; customize your expected income or cost assumptions to test your own scenario.";

    private static final String DISCLAIMER =
            "Illustrative model estimates for educational planning only (2025-2026 baseline). Not verified job offers, guaranteed salaries, or real-estate quotes.";

    public LocationComparisonDto compareLocations(
            String userCity,
            boolean willingToRelocate,
            BigDecimal expectedIncomeOverride,
            UserProfileDto userProfile,
            FinancialProfileDto finProfile,
            BigDecimal customLivingAdjustment) {

        BigDecimal userIncome = (expectedIncomeOverride != null && expectedIncomeOverride.compareTo(BigDecimal.ZERO) > 0)
                ? expectedIncomeOverride
                : (finProfile != null && finProfile.getCurrentMonthlyIncome() != null && finProfile.getCurrentMonthlyIncome().compareTo(BigDecimal.ZERO) > 0
                        ? finProfile.getCurrentMonthlyIncome()
                        : null);

        int expYears = (userProfile != null && userProfile.getExperienceYears() != null) ? userProfile.getExperienceYears() : 0;
        // Estimate monthly debt service conservatively at 3% of total debt if debts exist
        BigDecimal monthlyDebtAllowance = (finProfile != null && finProfile.getExistingDebts() != null && finProfile.getExistingDebts().compareTo(BigDecimal.ZERO) > 0)
                ? finProfile.getExistingDebts().multiply(new BigDecimal("0.03")).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal adj = customLivingAdjustment != null ? customLivingAdjustment : BigDecimal.ZERO;

        List<LocationComparisonDto.CityMetric> list = new ArrayList<>();

        list.add(buildCity("Remote (Work from Home)", "Any", "Tier 0 / Distributed",
                BigDecimal.ZERO, new BigDecimal("5000.00"), new BigDecimal("500.00"),
                new BigDecimal("2500.00"), new BigDecimal("2000.00"), BigDecimal.ZERO,
                new BigDecimal("40000.00"), new BigDecimal("120000.00"),
                userIncome, expYears, monthlyDebtAllowance, adj, true,
                "Software Engineering, Cloud, Tech Support, AI Workflows, Content",
                "Eliminates relocation cost and commute, though broadband, electricity, and home workspace expenses still apply."));

        list.add(buildCity("Eluru", "Andhra Pradesh", "Tier 3",
                new BigDecimal("6000.00"), new BigDecimal("4500.00"), new BigDecimal("1500.00"),
                new BigDecimal("1500.00"), new BigDecimal("1500.00"), new BigDecimal("5000.00"),
                new BigDecimal("22000.00"), new BigDecimal("55000.00"),
                userIncome, expYears, monthlyDebtAllowance, adj, false,
                "Agriculture Tech, Local Retail Digitization, Government Exam Hub, SMB Services",
                "Low housing and living costs make it practical for remote upskilling or local SMB consulting."));

        list.add(buildCity("Vijayawada", "Andhra Pradesh", "Tier 2",
                new BigDecimal("9500.00"), new BigDecimal("5500.00"), new BigDecimal("2500.00"),
                new BigDecimal("2000.00"), new BigDecimal("2000.00"), new BigDecimal("8000.00"),
                new BigDecimal("28000.00"), new BigDecimal("75000.00"),
                userIncome, expYears, monthlyDebtAllowance, adj, false,
                "Commercial Hub, IT Parks, Logistics, Healthcare, Education",
                "Regional commercial hub with moderate rent and expanding regional IT opportunities."));

        list.add(buildCity("Visakhapatnam", "Andhra Pradesh", "Tier 2",
                new BigDecimal("11000.00"), new BigDecimal("6000.00"), new BigDecimal("2500.00"),
                new BigDecimal("2200.00"), new BigDecimal("2300.00"), new BigDecimal("10000.00"),
                new BigDecimal("32000.00"), new BigDecimal("90000.00"),
                userIncome, expYears, monthlyDebtAllowance, adj, false,
                "Fintech Valley, IT SEZs, Maritime, Pharma, Technology Startups",
                "Growing coastal tech hub with IT SEZ employers and lower living costs than Tier 1 metros."));

        list.add(buildCity("Hyderabad", "Telangana", "Tier 1",
                new BigDecimal("16000.00"), new BigDecimal("7000.00"), new BigDecimal("3500.00"),
                new BigDecimal("2500.00"), new BigDecimal("3000.00"), new BigDecimal("18000.00"),
                new BigDecimal("45000.00"), new BigDecimal("150000.00"),
                userIncome, expYears, monthlyDebtAllowance, adj, false,
                "HITEC City Tech Hub, Global Capability Centers (GCCs), AI, BioTech, Product Startups",
                "Large enterprise and GCC job market; higher rent and commute costs require salary alignment."));

        list.add(buildCity("Bengaluru", "Karnataka", "Tier 1",
                new BigDecimal("22000.00"), new BigDecimal("8000.00"), new BigDecimal("4000.00"),
                new BigDecimal("3000.00"), new BigDecimal("3000.00"), new BigDecimal("25000.00"),
                new BigDecimal("55000.00"), new BigDecimal("180000.00"),
                userIncome, expYears, monthlyDebtAllowance, adj, false,
                "Venture-backed Startups, Global Tech Giants, DeepTech, AI R&D, Fintech",
                "Highest startup and tech role density alongside the highest Tier-1 rent and deposit requirements."));

        list.add(buildCity("Chennai", "Tamil Nadu", "Tier 1",
                new BigDecimal("14000.00"), new BigDecimal("6500.00"), new BigDecimal("3000.00"),
                new BigDecimal("2500.00"), new BigDecimal("2000.00"), new BigDecimal("15000.00"),
                new BigDecimal("38000.00"), new BigDecimal("130000.00"),
                userIncome, expYears, monthlyDebtAllowance, adj, false,
                "SaaS Corridor (OMR), AutoTech, Hardware, Cloud Services",
                "Strong B2B SaaS and enterprise engineering market with moderate metro rental costs."));

        return LocationComparisonDto.builder()
                .userCity(userCity != null && !userCity.isBlank() ? userCity : "Not Specified")
                .willingToRelocate(willingToRelocate)
                .baseIncomeUsed(userIncome != null ? userIncome : BigDecimal.ZERO)
                .monthlyDebtAllowance(monthlyDebtAllowance)
                .methodologyNote(METHODOLOGY_NOTE)
                .disclaimer(DISCLAIMER)
                .cityComparisons(list)
                .build();
    }

    private LocationComparisonDto.CityMetric buildCity(
            String cityName, String state, String tier,
            BigDecimal rent, BigDecimal food, BigDecimal transport, BigDecimal utilities, BigDecimal other,
            BigDecimal relocationCost, BigDecimal entryMedian, BigDecimal seniorMedian,
            BigDecimal userIncomeOverride, int expYears, BigDecimal debtAllowance, BigDecimal customAdjustment,
            boolean isRemote, String industries, String reason) {

        BigDecimal nonRentLiving = food.add(transport).add(utilities).add(other).add(customAdjustment).max(BigDecimal.ZERO);
        BigDecimal totalLivingOutflow = rent.add(nonRentLiving).add(debtAllowance);

        // If user provided expectedIncome or has an active income, use it; otherwise interpolate from city median by experience (0..8+ yrs)
        BigDecimal estimatedIncome;
        if (userIncomeOverride != null) {
            estimatedIncome = userIncomeOverride;
        } else {
            double expFactor = Math.min(1.0, Math.max(0.0, expYears / 8.0));
            estimatedIncome = entryMedian.add(
                    seniorMedian.subtract(entryMedian).multiply(BigDecimal.valueOf(expFactor))
            ).setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal netSavings = estimatedIncome.subtract(totalLivingOutflow).setScale(2, RoundingMode.HALF_UP);

        return LocationComparisonDto.CityMetric.builder()
                .cityName(cityName)
                .state(state)
                .tier(tier)
                .averageMonthlyRent(rent)
                .foodCost(food)
                .transportCost(transport)
                .utilitiesCost(utilities)
                .otherLivingCost(other)
                .monthlyLivingCost(nonRentLiving)
                .estimatedRelocationCost(relocationCost)
                .medianEntryTechSalary(entryMedian)
                .medianSeniorSalary(seniorMedian)
                .estimatedMonthlyIncome(estimatedIncome)
                .projectedNetMonthlySavings(netSavings)
                .keyIndustries(industries)
                .suitabilityReason(reason)
                .dataLabel("MODEL_ESTIMATE")
                .sourceNote("Illustrative baseline estimate (2025-2026); adjust expected income to model your offer.")
                .isRemote(isRemote)
                .build();
    }
}
