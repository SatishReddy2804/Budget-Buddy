package com.budgetbuddy.platform.peace.controller;

import com.budgetbuddy.platform.common.dto.ApiResponse;
import com.budgetbuddy.platform.peace.model.CareerRoadmap;
import com.budgetbuddy.platform.peace.service.RoadmapService;
import com.budgetbuddy.platform.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/roadmaps")
@RequiredArgsConstructor
@Tag(name = "Career Roadmaps", description = "Structured career milestones and advancement roadmaps")
public class RoadmapController {

    private final RoadmapService roadmapService;

    @GetMapping("/active")
    @Operation(summary = "Get user's current active career roadmap")
    public ResponseEntity<ApiResponse<CareerRoadmap>> getActiveRoadmap(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        CareerRoadmap roadmap = roadmapService.getActiveRoadmap(userPrincipal.getId());
        return ResponseEntity.ok(ApiResponse.success(roadmap));
    }

    @PostMapping("/select-opportunity/{opportunityId}")
    @Operation(summary = "Generate or reset structured roadmap from an opportunity")
    public ResponseEntity<ApiResponse<CareerRoadmap>> createRoadmap(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long opportunityId,
            @RequestBody(required = false) Map<String, String> body) {
        String title = body != null ? body.get("title") : null;
        CareerRoadmap roadmap = roadmapService.createOrUpdateRoadmap(userPrincipal.getId(), opportunityId, title);
        return ResponseEntity.ok(ApiResponse.success("Roadmap created successfully", roadmap));
    }

    @PostMapping("/milestones/{milestoneId}/toggle")
    @Operation(summary = "Mark a roadmap milestone as completed or incomplete")
    public ResponseEntity<ApiResponse<CareerRoadmap>> toggleMilestone(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long milestoneId,
            @RequestBody(required = false) Map<String, Boolean> body) {
        boolean completed = body == null || Boolean.TRUE.equals(body.getOrDefault("completed", true));
        CareerRoadmap updated = roadmapService.toggleMilestoneCompletion(userPrincipal.getId(), milestoneId, completed);
        return ResponseEntity.ok(ApiResponse.success("Milestone updated", updated));
    }

    @PatchMapping("/{roadmapId}/status")
    @Operation(summary = "Pause, resume, or complete a roadmap without losing history")
    public ResponseEntity<ApiResponse<CareerRoadmap>> updateStatus(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @PathVariable Long roadmapId,
            @RequestBody Map<String, String> body) {
        CareerRoadmap updated = roadmapService.updateRoadmapStatus(userPrincipal.getId(), roadmapId, body.get("status"));
        return ResponseEntity.ok(ApiResponse.success("Roadmap status updated", updated));
    }
}
