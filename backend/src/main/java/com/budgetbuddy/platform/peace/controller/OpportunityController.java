package com.budgetbuddy.platform.peace.controller;

import com.budgetbuddy.platform.common.dto.ApiResponse;
import com.budgetbuddy.platform.peace.dto.OpportunityMatchDto;
import com.budgetbuddy.platform.peace.model.Opportunity;
import com.budgetbuddy.platform.peace.service.OpportunityService;
import com.budgetbuddy.platform.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/opportunities")
@RequiredArgsConstructor
@Tag(name = "Opportunities", description = "Personalized income, freelancing, and career advancement opportunities")
public class OpportunityController {

    private final OpportunityService opportunityService;

    @GetMapping
    @Operation(summary = "Get personalized ranked list of opportunities with optional filters")
    public ResponseEntity<ApiResponse<List<OpportunityMatchDto>>> getOpportunities(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal maxCapital,
            @RequestParam(required = false) BigDecimal maxDailyHours,
            @RequestParam(required = false) String riskLevel) {
        Long userId = userPrincipal != null ? userPrincipal.getId() : null;
        List<OpportunityMatchDto> list = opportunityService.getPersonalizedOpportunities(
                userId, category, maxCapital, maxDailyHours, riskLevel);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get detailed opportunity specification by ID")
    public ResponseEntity<ApiResponse<Opportunity>> getOpportunity(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(opportunityService.getOpportunityById(id)));
    }
}
