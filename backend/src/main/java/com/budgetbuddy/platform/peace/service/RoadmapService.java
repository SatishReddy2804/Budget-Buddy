package com.budgetbuddy.platform.peace.service;

import com.budgetbuddy.platform.common.exception.BadRequestException;
import com.budgetbuddy.platform.common.exception.ResourceNotFoundException;
import com.budgetbuddy.platform.peace.model.CareerRoadmap;
import com.budgetbuddy.platform.peace.model.Opportunity;
import com.budgetbuddy.platform.peace.model.RoadmapMilestone;
import com.budgetbuddy.platform.peace.repository.CareerRoadmapRepository;
import com.budgetbuddy.platform.peace.repository.OpportunityRepository;
import com.budgetbuddy.platform.peace.repository.RoadmapMilestoneRepository;
import com.budgetbuddy.platform.user.model.User;
import com.budgetbuddy.platform.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoadmapService {

    private final CareerRoadmapRepository roadmapRepository;
    private final RoadmapMilestoneRepository milestoneRepository;
    private final OpportunityRepository opportunityRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public CareerRoadmap getActiveRoadmap(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        return roadmapRepository.findFirstByUserAndStatusOrderByCreatedAtDesc(user, "ACTIVE")
                .orElse(null);
    }

    @Transactional
    public CareerRoadmap createOrUpdateRoadmap(Long userId, Long opportunityId, String customTitle) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
        Opportunity opp = opportunityRepository.findById(opportunityId)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found: " + opportunityId));

        // Pause any previously active roadmap rather than leaving multiple ACTIVE roadmaps
        roadmapRepository.findFirstByUserAndStatusOrderByCreatedAtDesc(user, "ACTIVE")
                .ifPresent(prev -> {
                    prev.setStatus("PAUSED");
                    roadmapRepository.save(prev);
                });

        String title = customTitle != null && !customTitle.isBlank() ? customTitle : opp.getTitle() + " Mastery Roadmap";

        CareerRoadmap roadmap = CareerRoadmap.builder()
                .user(user)
                .opportunity(opp)
                .title(title)
                .overallPhase("FOUNDATION")
                .totalPhases(5)
                .currentPhase(1)
                .startDate(LocalDate.now())
                .targetEndDate(LocalDate.now().plusWeeks(opp.getTimeToFirstRevenueWeeks() + opp.getLearningCurveWeeks()))
                .status("ACTIVE")
                .build();

        roadmap = roadmapRepository.save(roadmap);

        String skills = opp.getRequiredSkills() != null ? opp.getRequiredSkills() : "core domain skills";

        List<RoadmapMilestone> milestones = List.of(
                RoadmapMilestone.builder()
                        .roadmap(roadmap)
                        .phaseNumber(1)
                        .title("Phase 1: Foundation & Skill Gap Closure")
                        .description("Learn fundamentals of " + skills + " and configure your practice environment.")
                        .targetCompletionDays(14)
                        .isCompleted(false)
                        .build(),
                RoadmapMilestone.builder()
                        .roadmap(roadmap)
                        .phaseNumber(2)
                        .title("Phase 2: Practical Implementation & Mini-Projects")
                        .description("Build 3 hands-on exercises demonstrating applied competence in " + opp.getTitle() + ".")
                        .targetCompletionDays(21)
                        .isCompleted(false)
                        .build(),
                RoadmapMilestone.builder()
                        .roadmap(roadmap)
                        .phaseNumber(3)
                        .title("Phase 3: Portfolio Artifact & Service Offer")
                        .description("Publish a verifiable portfolio case study, repository, or clear service offering.")
                        .targetCompletionDays(14)
                        .isCompleted(false)
                        .build(),
                RoadmapMilestone.builder()
                        .roadmap(roadmap)
                        .phaseNumber(4)
                        .title("Phase 4: Client Outreach & Applications")
                        .description("Submit targeted applications or pitch 15 prospective clients.")
                        .targetCompletionDays(21)
                        .isCompleted(false)
                        .build(),
                RoadmapMilestone.builder()
                        .roadmap(roadmap)
                        .phaseNumber(5)
                        .title("Phase 5: Income Execution & Retention")
                        .description("Deliver initial paid work, collect feedback, and stabilize recurring income.")
                        .targetCompletionDays(30)
                        .isCompleted(false)
                        .build()
        );

        milestoneRepository.saveAll(milestones);
        roadmap.setMilestones(new ArrayList<>(milestones));
        return roadmap;
    }

    @Transactional
    public CareerRoadmap toggleMilestoneCompletion(Long userId, Long milestoneId, boolean completed) {
        RoadmapMilestone milestone = milestoneRepository.findById(milestoneId)
                .orElseThrow(() -> new ResourceNotFoundException("Milestone not found: " + milestoneId));

        CareerRoadmap roadmap = milestone.getRoadmap();
        if (!roadmap.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Milestone not found");
        }

        milestone.setCompleted(completed);
        milestone.setCompletedAt(completed ? Instant.now() : null);
        milestoneRepository.save(milestone);

        List<RoadmapMilestone> all = milestoneRepository.findByRoadmapOrderByPhaseNumberAsc(roadmap);
        long doneCount = all.stream().filter(RoadmapMilestone::isCompleted).count();
        int nextPhase = all.stream().filter(m -> !m.isCompleted()).mapToInt(RoadmapMilestone::getPhaseNumber).min()
                .orElse(roadmap.getTotalPhases());

        roadmap.setCurrentPhase(nextPhase);
        if (doneCount == all.size()) {
            roadmap.setOverallPhase("COMPLETED");
            roadmap.setStatus("COMPLETED");
        } else if (doneCount >= 3) {
            roadmap.setOverallPhase("EXECUTION");
        } else if (doneCount >= 1) {
            roadmap.setOverallPhase("SKILL_BUILDING");
        } else {
            roadmap.setOverallPhase("FOUNDATION");
        }

        return roadmapRepository.save(roadmap);
    }

    @Transactional
    public CareerRoadmap updateRoadmapStatus(Long userId, Long roadmapId, String status) {
        CareerRoadmap roadmap = roadmapRepository.findById(roadmapId)
                .orElseThrow(() -> new ResourceNotFoundException("Roadmap not found: " + roadmapId));
        if (!roadmap.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Roadmap not found");
        }
        String upper = status != null ? status.toUpperCase() : "";
        if (!upper.equals("ACTIVE") && !upper.equals("PAUSED") && !upper.equals("COMPLETED")) {
            throw new BadRequestException("Invalid roadmap status. Allowed: ACTIVE, PAUSED, COMPLETED");
        }
        roadmap.setStatus(upper);
        return roadmapRepository.save(roadmap);
    }
}
