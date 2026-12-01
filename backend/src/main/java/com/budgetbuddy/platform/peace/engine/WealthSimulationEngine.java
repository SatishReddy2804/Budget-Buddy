package com.budgetbuddy.platform.peace.engine;

import com.budgetbuddy.platform.peace.dto.WealthSimulationRequest;
import com.budgetbuddy.platform.peace.dto.WealthSimulationResult;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Component
public class WealthSimulationEngine {

    public static final String DISCLAIMER = "Educational insights and mathematical simulations only. " +
            "Not financial, investment, tax, legal, or medical advice. Illustrative return rates are not guaranteed.";

    public static final String FORMULA_DISCLOSURE =
            "Monthly compounding future value: FV = P*(1+i)^n + PMT * [((1+i)^n - 1) / i], where i = annualRate/12 and n = years*12. " +
            "For 0% growth: FV = P + PMT * n. Business profit = Business Revenue - Operating Expenses.";

    public WealthSimulationResult simulate(WealthSimulationRequest request) {
        BigDecimal startingCapital = nonNegative(request.getStartingCapital());
        BigDecimal employmentIncome = nonNegative(request.getCurrentMonthlyIncome());
        BigDecimal additionalIncome = nonNegative(request.getAdditionalMonthlyIncome());
        BigDecimal bizRevenue = nonNegative(request.getAdditionalBusinessRevenue());
        BigDecimal bizExpenses = nonNegative(request.getOperatingExpenses());
        BigDecimal bizProfit = bizRevenue.subtract(bizExpenses);
        BigDecimal personalExpenses = nonNegative(request.getMonthlyEssentialExpenses());
        BigDecimal existingDebts = nonNegative(request.getExistingDebts());
        BigDecimal targetWealth = request.getTargetWealthAmount().max(new BigDecimal("1000.00"));
        int years = Math.max(1, Math.min(30, request.getTargetDurationYears()));

        BigDecimal totalPersonalInflow = employmentIncome.add(additionalIncome).add(bizProfit);
        BigDecimal netCashFlow = totalPersonalInflow.subtract(personalExpenses);
        BigDecimal monthlySavingsCapacity = netCashFlow.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        BigDecimal monthlyDeficit = netCashFlow.compareTo(BigDecimal.ZERO) < 0
                ? netCashFlow.abs().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal runway = personalExpenses.compareTo(BigDecimal.ZERO) > 0
                ? startingCapital.divide(personalExpenses, 1, RoundingMode.HALF_UP)
                : new BigDecimal("99.9");

        BigDecimal emergencyReserve = personalExpenses.multiply(new BigDecimal("6")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal emergencyGap = emergencyReserve.subtract(startingCapital).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        BigDecimal consRate = clampRate(request.getConservativeRatePercent(), new BigDecimal("5.0"));
        BigDecimal modRate = clampRate(request.getModerateRatePercent(), new BigDecimal("8.0"));
        BigDecimal ambRate = clampRate(request.getAmbitiousRatePercent(), new BigDecimal("11.0"));

        WealthSimulationResult.ScenarioProjection zeroGrowth =
                calculateScenario("Zero Growth (0%)", BigDecimal.ZERO, startingCapital, monthlySavingsCapacity, targetWealth, years);
        WealthSimulationResult.ScenarioProjection conservative =
                calculateScenario("Conservative", consRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP),
                        startingCapital, monthlySavingsCapacity, targetWealth, years);
        WealthSimulationResult.ScenarioProjection moderate =
                calculateScenario("Moderate", modRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP),
                        startingCapital, monthlySavingsCapacity, targetWealth, years);
        WealthSimulationResult.ScenarioProjection ambitious =
                calculateScenario("Ambitious", ambRate.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP),
                        startingCapital, monthlySavingsCapacity, targetWealth, years);

        // Effective target considering existing debts if any
        BigDecimal reqMonthly = moderate.getRequiredMonthlyContribution();
        BigDecimal shortfall = moderate.getMonthlyShortfall();
        if (monthlyDeficit.compareTo(BigDecimal.ZERO) > 0) {
            shortfall = reqMonthly.add(monthlyDeficit).setScale(2, RoundingMode.HALF_UP);
        }

        String feasibilityStatus;
        String feasibilityExplanation;

        if (monthlyDeficit.compareTo(BigDecimal.ZERO) > 0) {
            feasibilityStatus = "NOT_REALISTIC_WITH_CURRENT_INPUTS";
            feasibilityExplanation = String.format(
                    "Your current monthly expenses exceed total monthly inflow by ₹%s/month (negative cash flow). " +
                    "Eliminating this deficit and building an emergency reserve of ₹%s should precede wealth accumulation.",
                    monthlyDeficit.setScale(0, RoundingMode.HALF_UP), emergencyReserve.setScale(0, RoundingMode.HALF_UP)
            );
        } else if (years <= 2 && targetWealth.compareTo(startingCapital.multiply(new BigDecimal("100.0"))) > 0
                && targetWealth.compareTo(new BigDecimal("5000000.00")) >= 0) {
            feasibilityStatus = "NOT_REALISTIC_WITH_CURRENT_INPUTS";
            feasibilityExplanation = String.format(
                    "Reaching ₹%s in %d year(s) from ₹%s is unrealistic (requires ₹%s/month). Extend the horizon or adjust the target milestone.",
                    targetWealth.setScale(0, RoundingMode.HALF_UP), years, startingCapital.setScale(0, RoundingMode.HALF_UP), reqMonthly.setScale(0, RoundingMode.HALF_UP)
            );
        } else if (shortfall.compareTo(BigDecimal.ZERO) <= 0) {
            feasibilityStatus = "REALISTIC";
            feasibilityExplanation = String.format(
                    "Your monthly savings capacity of ₹%s meets the required contribution of ₹%s under illustrative %s%% moderate growth.",
                    monthlySavingsCapacity.setScale(0, RoundingMode.HALF_UP), reqMonthly.setScale(0, RoundingMode.HALF_UP), modRate.stripTrailingZeros().toPlainString()
            );
        } else if (shortfall.compareTo(new BigDecimal("25000.00")) <= 0) {
            feasibilityStatus = "AMBITIOUS";
            feasibilityExplanation = String.format(
                    "You have a monthly contribution gap of ₹%s/month. Extending the timeline or adding side income can close this gap.",
                    shortfall.setScale(0, RoundingMode.HALF_UP)
            );
        } else if (shortfall.compareTo(new BigDecimal("75000.00")) <= 0) {
            feasibilityStatus = "VERY_AMBITIOUS";
            feasibilityExplanation = String.format(
                    "A gap of ₹%s/month requires significant income expansion, expense optimization, or a longer horizon.",
                    shortfall.setScale(0, RoundingMode.HALF_UP)
            );
        } else {
            feasibilityStatus = "NOT_REALISTIC_WITH_CURRENT_INPUTS";
            feasibilityExplanation = String.format(
                    "A gap of ₹%s/month is not realistic with current inputs. Consider extending the target duration or setting an intermediate milestone.",
                    shortfall.setScale(0, RoundingMode.HALF_UP)
            );
        }

        if (existingDebts.compareTo(BigDecimal.ZERO) > 0) {
            feasibilityExplanation += String.format(" Note: Existing debt obligations of ₹%s should be factored into repayment planning.",
                    existingDebts.setScale(0, RoundingMode.HALF_UP));
        }

        String assumptions = String.format(
                "Illustrative annual rates: Zero (0%%), Conservative (%s%%), Moderate (%s%%), Ambitious (%s%%). " +
                "6-month emergency reserve benchmark used. Existing debts tracked: ₹%s.",
                consRate.stripTrailingZeros().toPlainString(),
                modRate.stripTrailingZeros().toPlainString(),
                ambRate.stripTrailingZeros().toPlainString(),
                existingDebts.setScale(0, RoundingMode.HALF_UP)
        );

        List<WealthSimulationResult.SensitivityItem> sensitivity = generateSensitivity(
                startingCapital, totalPersonalInflow, personalExpenses, targetWealth, years, modRate);

        return WealthSimulationResult.builder()
                .feasibilityStatus(feasibilityStatus)
                .feasibilityExplanation(feasibilityExplanation)
                .employmentIncome(employmentIncome.setScale(2, RoundingMode.HALF_UP))
                .businessRevenue(bizRevenue.setScale(2, RoundingMode.HALF_UP))
                .businessExpenses(bizExpenses.setScale(2, RoundingMode.HALF_UP))
                .businessProfit(bizProfit.setScale(2, RoundingMode.HALF_UP))
                .monthlySavingsCapacity(monthlySavingsCapacity)
                .monthlyCashFlowDeficit(monthlyDeficit)
                .emergencyReserveNeeded(emergencyReserve)
                .emergencyFundGap(emergencyGap)
                .financialRunwayMonths(runway)
                .zeroGrowthScenario(zeroGrowth)
                .conservativeScenario(conservative)
                .moderateScenario(moderate)
                .ambitiousScenario(ambitious)
                .sensitivityAnalysis(sensitivity)
                .formulaDisclosure(FORMULA_DISCLOSURE)
                .assumptionsUsed(assumptions)
                .educationalDisclaimer(DISCLAIMER)
                .build();
    }

    private WealthSimulationResult.ScenarioProjection calculateScenario(
            String name, BigDecimal annualRate, BigDecimal startCapital, BigDecimal currentSavingsCapacity, BigDecimal target, int years) {

        int months = years * 12;
        double r = annualRate.doubleValue();
        double fvPrincipal;
        double annuityFactor;

        if (r <= 0.0) {
            fvPrincipal = startCapital.doubleValue();
            annuityFactor = months;
        } else {
            double i = r / 12.0;
            fvPrincipal = startCapital.doubleValue() * Math.pow(1.0 + i, months);
            annuityFactor = (Math.pow(1.0 + i, months) - 1.0) / i;
        }

        double remainingTarget = Math.max(0.0, target.doubleValue() - fvPrincipal);
        double requiredMonthlyPmt = (remainingTarget > 0 && annuityFactor > 0) ? (remainingTarget / annuityFactor) : 0.0;
        BigDecimal reqMonthly = BigDecimal.valueOf(requiredMonthlyPmt).setScale(2, RoundingMode.HALF_UP);

        BigDecimal shortfall = reqMonthly.subtract(currentSavingsCapacity).max(BigDecimal.ZERO);

        double fvSavings = currentSavingsCapacity.doubleValue() * annuityFactor;
        BigDecimal projectedWealth = BigDecimal.valueOf(fvPrincipal + fvSavings).setScale(2, RoundingMode.HALF_UP);

        List<WealthSimulationResult.YearlyMilestone> milestones = new ArrayList<>();
        BigDecimal currentBalance = startCapital;
        BigDecimal annualContribution = reqMonthly.multiply(BigDecimal.valueOf(12));

        for (int yr = 1; yr <= years; yr++) {
            BigDecimal startBal = currentBalance;
            BigDecimal returns = annualRate.compareTo(BigDecimal.ZERO) > 0
                    ? startBal.add(annualContribution.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP))
                            .multiply(annualRate).setScale(2, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            BigDecimal endBal = startBal.add(annualContribution).add(returns);

            milestones.add(WealthSimulationResult.YearlyMilestone.builder()
                    .year(yr)
                    .beginningBalance(startBal.setScale(2, RoundingMode.HALF_UP))
                    .annualContribution(annualContribution)
                    .estimatedReturns(returns)
                    .endingBalance(endBal.setScale(2, RoundingMode.HALF_UP))
                    .build());
            currentBalance = endBal;
        }

        return WealthSimulationResult.ScenarioProjection.builder()
                .scenarioName(name)
                .assumedAnnualReturnRate(annualRate.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.HALF_UP))
                .requiredMonthlyContribution(reqMonthly)
                .monthlyShortfall(shortfall)
                .requiredAdditionalIncome(shortfall)
                .projectedAccumulatedWealth(projectedWealth)
                .estimatedCompletionYears(BigDecimal.valueOf(years))
                .yearlyMilestones(milestones)
                .build();
    }

    private List<WealthSimulationResult.SensitivityItem> generateSensitivity(
            BigDecimal startCapital, BigDecimal totalInflow, BigDecimal expenses, BigDecimal target, int years, BigDecimal modRatePct) {
        BigDecimal modRate = modRatePct.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP);
        List<WealthSimulationResult.SensitivityItem> list = new ArrayList<>();

        // +10% Income (compound math)
        BigDecimal boostedCapacity = totalInflow.multiply(new BigDecimal("1.10")).subtract(expenses).max(BigDecimal.ZERO);
        WealthSimulationResult.ScenarioProjection boostedProj =
                calculateScenario("Boosted", modRate, startCapital, boostedCapacity, target, years);
        list.add(WealthSimulationResult.SensitivityItem.builder()
                .factor("Income Enhancement (+10%)")
                .changeDescription("+10% monthly inflow compounded at " + modRatePct.stripTrailingZeros().toPlainString() + "%")
                .revisedProjectedWealth(boostedProj.getProjectedAccumulatedWealth())
                .outcomeImpact("Increases projected wealth with compound contribution growth")
                .build());

        // -10% Expenses (compound math)
        BigDecimal trimmedCapacity = totalInflow.subtract(expenses.multiply(new BigDecimal("0.90"))).max(BigDecimal.ZERO);
        WealthSimulationResult.ScenarioProjection trimmedProj =
                calculateScenario("Trimmed", modRate, startCapital, trimmedCapacity, target, years);
        list.add(WealthSimulationResult.SensitivityItem.builder()
                .factor("Expense Optimization (-10%)")
                .changeDescription("10% reduction in monthly essential expenses")
                .revisedProjectedWealth(trimmedProj.getProjectedAccumulatedWealth())
                .outcomeImpact("Frees monthly cash flow into compounding savings")
                .build());

        // +2 Years Horizon (compound math)
        BigDecimal baseCapacity = totalInflow.subtract(expenses).max(BigDecimal.ZERO);
        WealthSimulationResult.ScenarioProjection extendedProj =
                calculateScenario("Extended", modRate, startCapital, baseCapacity, target, Math.min(30, years + 2));
        list.add(WealthSimulationResult.SensitivityItem.builder()
                .factor("Time Horizon (+2 Years)")
                .changeDescription("Extending target duration from " + years + " to " + Math.min(30, years + 2) + " years")
                .revisedProjectedWealth(extendedProj.getProjectedAccumulatedWealth())
                .outcomeImpact("Reduces required monthly savings via longer compounding")
                .build());

        return list;
    }

    private BigDecimal nonNegative(BigDecimal val) {
        return val != null ? val.max(BigDecimal.ZERO) : BigDecimal.ZERO;
    }

    private BigDecimal clampRate(BigDecimal val, BigDecimal defaultVal) {
        if (val == null) return defaultVal;
        return val.max(BigDecimal.ZERO).min(new BigDecimal("25.0"));
    }
}
