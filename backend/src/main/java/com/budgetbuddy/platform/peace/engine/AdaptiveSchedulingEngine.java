package com.budgetbuddy.platform.peace.engine;

import com.budgetbuddy.platform.common.exception.ResourceNotFoundException;
import com.budgetbuddy.platform.peace.dto.MissedDayRequest;
import com.budgetbuddy.platform.peace.model.*;
import com.budgetbuddy.platform.peace.repository.*;
import com.budgetbuddy.platform.user.model.User;
import com.budgetbuddy.platform.user.model.UserProfile;
import com.budgetbuddy.platform.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AdaptiveSchedulingEngine {

    private final DailyPlanRepository dailyPlanRepository;
    private final TaskRepository taskRepository;
    private final PendingTaskRepository pendingTaskRepository;
    private final ReschedulingHistoryRepository reschedulingHistoryRepository;
    private final UserProfileRepository userProfileRepository;
    private final RoadmapMilestoneRepository milestoneRepository;

    @Transactional
    public DailyPlan getOrCreateDailyPlan(User user, LocalDate date, CareerRoadmap roadmap) {
        return dailyPlanRepository.findByUserAndPlanDate(user, date)
                .orElseGet(() -> createNewDailyPlan(user, date, roadmap));
    }

    public int resolveUserAvailableMinutes(User user) {
        return userProfileRepository.findByUser(user)
                .map(UserProfile::getDailyAvailableHours)
                .filter(h -> h != null && h.compareTo(BigDecimal.ZERO) > 0)
                .map(h -> h.multiply(BigDecimal.valueOf(60)).setScale(0, RoundingMode.HALF_UP).intValue())
                .map(m -> Math.max(30, Math.min(720, m)))
                .orElse(240);
    }

    @Transactional
    public DailyPlan createNewDailyPlan(User user, LocalDate date, CareerRoadmap roadmap) {
        int availableMinutes = resolveUserAvailableMinutes(user);

        DailyPlan plan = DailyPlan.builder()
                .user(user)
                .planDate(date)
                .totalAvailableMinutes(availableMinutes)
                .scheduledMinutes(availableMinutes)
                .completedMinutes(0)
                .completionPercentage(BigDecimal.ZERO)
                .isUnavailableDay(false)
                .status("IN_PROGRESS")
                .build();

        plan = dailyPlanRepository.save(plan);

        UserProfile profile = userProfileRepository.findByUser(user).orElse(null);
        String focusArea = (roadmap != null && roadmap.getOpportunity() != null)
                ? roadmap.getOpportunity().getTitle()
                : "Career & Income Advancement";

        RoadmapMilestone activeMilestone = null;
        if (roadmap != null) {
            List<RoadmapMilestone> milestones = milestoneRepository.findByRoadmapOrderByPhaseNumberAsc(roadmap);
            activeMilestone = milestones.stream().filter(m -> !m.isCompleted()).findFirst().orElse(null);
        }

        String milestoneContext = activeMilestone != null
                ? activeMilestone.getTitle() + " (" + activeMilestone.getDescription() + ")"
                : focusArea;

        String skillTarget = (profile != null && profile.getSkillsToLearn() != null && !profile.getSkillsToLearn().isBlank())
                ? profile.getSkillsToLearn()
                : (roadmap != null && roadmap.getOpportunity() != null && roadmap.getOpportunity().getRequiredSkills() != null
                        ? roadmap.getOpportunity().getRequiredSkills()
                        : "core domain skills");

        // Allocate the user's actual availableMinutes across the 7 structured PEACE tasks
        int[] weights = {8, 25, 31, 17, 6, 8, 5}; // sums to 100
        int[] mins = allocateMinutes(availableMinutes, weights);

        List<Task> defaultTasks = List.of(
                Task.builder()
                        .dailyPlan(plan)
                        .user(user)
                        .title("Morning Clarity: " + focusArea)
                        .category("MORNING_FOCUS")
                        .description("Align today's " + availableMinutes + "-minute schedule around your active objective.")
                        .instructions("Review current milestone: " + milestoneContext + ". Confirm top 2 deliverables.")
                        .expectedResult("Written focus priorities for today.")
                        .priority("HIGH")
                        .estimatedMinutes(mins[0])
                        .actualMinutes(0)
                        .status("NOT_STARTED")
                        .dueDate(date)
                        .build(),

                Task.builder()
                        .dailyPlan(plan)
                        .user(user)
                        .milestone(activeMilestone)
                        .title("Skill Building: " + skillTarget)
                        .category("SKILL_LEARNING")
                        .description("Deliberate study and hands-on practice targeting: " + skillTarget + ".")
                        .instructions("Complete 1 focused module or hands-on exercise advancing " + milestoneContext + ".")
                        .expectedResult("Notes, code commit, or completed practice artifact.")
                        .priority("HIGH")
                        .estimatedMinutes(mins[1])
                        .actualMinutes(0)
                        .status("NOT_STARTED")
                        .dueDate(date)
                        .build(),

                Task.builder()
                        .dailyPlan(plan)
                        .user(user)
                        .milestone(activeMilestone)
                        .title("Income Execution: " + (activeMilestone != null ? activeMilestone.getTitle() : focusArea))
                        .category("INCOME_TASK")
                        .description("Build portfolio proof, client deliverable, or monetizable service asset.")
                        .instructions("Produce tangible work toward: " + milestoneContext + ".")
                        .expectedResult("Completed deliverable or verifiable progress toward revenue.")
                        .priority("HIGH")
                        .estimatedMinutes(mins[2])
                        .actualMinutes(0)
                        .status("NOT_STARTED")
                        .dueDate(date)
                        .build(),

                Task.builder()
                        .dailyPlan(plan)
                        .user(user)
                        .title("Outreach & Applications Pipeline")
                        .category("CLIENT_OUTREACH")
                        .description("Send targeted job applications, client proposals, or networking follow-ups.")
                        .instructions("Submit 2 tailored applications or reach out to 2 prospective clients for " + focusArea + ".")
                        .expectedResult("Recorded outreach or submitted applications.")
                        .priority("MEDIUM")
                        .estimatedMinutes(mins[3])
                        .actualMinutes(0)
                        .status("NOT_STARTED")
                        .dueDate(date)
                        .build(),

                Task.builder()
                        .dailyPlan(plan)
                        .user(user)
                        .title("Daily Expense & Savings Discipline")
                        .category("SAVINGS_ACTION")
                        .description("Log today's expenses/receipts and review remaining category budget.")
                        .instructions("Record receipts in Budget Buddy Expense Manager and verify today's spending.")
                        .expectedResult("Up-to-date transaction ledger.")
                        .priority("MEDIUM")
                        .estimatedMinutes(mins[4])
                        .actualMinutes(0)
                        .status("NOT_STARTED")
                        .dueDate(date)
                        .build(),

                Task.builder()
                        .dailyPlan(plan)
                        .user(user)
                        .title("Physical Health & Cognitive Recharge")
                        .category("HEALTH_ACTION")
                        .description("Step away from screens for movement, hydration, and posture reset.")
                        .instructions("Take a short walk, stretch, and hydrate.")
                        .expectedResult("Sustained energy without burnout.")
                        .priority("MEDIUM")
                        .estimatedMinutes(mins[5])
                        .actualMinutes(0)
                        .status("NOT_STARTED")
                        .dueDate(date)
                        .build(),

                Task.builder()
                        .dailyPlan(plan)
                        .user(user)
                        .title("Evening Review & Next-Day Prep")
                        .category("REVIEW_TASK")
                        .description("Review completed tasks, log actual time spent, and mark blockers.")
                        .instructions("Check off completed items in Budget Buddy and note tomorrow's priority.")
                        .expectedResult("Clean daily closure and updated progress.")
                        .priority("LOW")
                        .estimatedMinutes(mins[6])
                        .actualMinutes(0)
                        .status("NOT_STARTED")
                        .dueDate(date)
                        .build()
        );

        taskRepository.saveAll(defaultTasks);
        plan.setTasks(new ArrayList<>(defaultTasks));
        return recalculateDailyPlan(plan);
    }

    private int[] allocateMinutes(int totalMinutes, int[] weights) {
        int[] result = new int[weights.length];
        int allocated = 0;
        for (int i = 0; i < weights.length - 1; i++) {
            int m = Math.max(5, (int) Math.round(totalMinutes * (weights[i] / 100.0)));
            result[i] = m;
            allocated += m;
        }
        int remaining = totalMinutes - allocated;
        if (remaining >= 5) {
            result[weights.length - 1] = remaining;
        } else {
            // Adjust largest slot (index 2) so total matches availableMinutes exactly
            result[weights.length - 1] = 5;
            int excess = (allocated + 5) - totalMinutes;
            if (result[2] - excess >= 5) {
                result[2] -= excess;
            }
        }
        return result;
    }

    @Transactional
    public DailyPlan updateTaskCompletion(User user, Long taskId, boolean completed, Integer actualMinutes) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        if (!task.getUser().getId().equals(user.getId())) {
            throw new ResourceNotFoundException("Task does not belong to user");
        }

        task.setStatus(completed ? "COMPLETED" : "IN_PROGRESS");
        task.setCompletedAt(completed ? Instant.now() : null);
        if (actualMinutes != null && actualMinutes > 0) {
            task.setActualMinutes(actualMinutes);
        } else if (completed && task.getActualMinutes() == 0) {
            task.setActualMinutes(task.getEstimatedMinutes());
        }
        taskRepository.save(task);

        pendingTaskRepository.findByOriginalTaskIdAndIsResolvedFalse(task.getId())
                .ifPresent(p -> {
                    p.setResolved(true);
                    p.setResolvedAt(Instant.now());
                    pendingTaskRepository.save(p);
                });

        return recalculateDailyPlan(task.getDailyPlan());
    }

    @Transactional
    public DailyPlan handleMissedOrUnavailableDay(User user, MissedDayRequest request) {
        LocalDate date = request.getDate() != null ? request.getDate() : LocalDate.now();
        DailyPlan plan = getOrCreateDailyPlan(user, date, null);

        boolean isEmergency = "HEALTH".equalsIgnoreCase(request.getReasonCategory()) ||
                              "FAMILY_EMERGENCY".equalsIgnoreCase(request.getReasonCategory());

        plan.setUnavailableDay(true);
        plan.setUnavailableReason(request.getReasonCategory());
        plan.setStatus(isEmergency ? "POSTPONED" : "MISSED");

        List<Task> allTasks = taskRepository.findByDailyPlanOrderByCreatedAtAsc(plan);
        List<Task> incompleteTasks = allTasks.stream()
                .filter(t -> !"COMPLETED".equalsIgnoreCase(t.getStatus()))
                .toList();

        int dailyCapacity = resolveUserAvailableMinutes(user);
        int carriedCount = 0;

        for (Task t : incompleteTasks) {
            // Prevent duplicate pending tasks for the same original task
            if (pendingTaskRepository.findByOriginalTaskIdAndIsResolvedFalse(t.getId()).isPresent()) {
                continue;
            }

            t.setStatus(isEmergency ? "RESCHEDULED" : "PENDING");
            t.setCarryForwardCount(t.getCarryForwardCount() + 1);
            taskRepository.save(t);

            LocalDate targetDate = findNextAvailableDate(user, date, t.getEstimatedMinutes(), dailyCapacity);

            PendingTask pending = PendingTask.builder()
                    .user(user)
                    .originalTask(t)
                    .originalDate(date)
                    .carriedToDate(targetDate)
                    .reason(request.getReasonCategory() + (request.getExplanation() != null && !request.getExplanation().isBlank()
                            ? ": " + request.getExplanation() : ""))
                    .isResolved(false)
                    .build();
            pendingTaskRepository.save(pending);
            carriedCount++;
        }

        if (carriedCount > 0) {
            ReschedulingHistory history = ReschedulingHistory.builder()
                    .user(user)
                    .reasonCategory(request.getReasonCategory())
                    .explanation(request.getExplanation())
                    .rescheduledTaskCount(carriedCount)
                    .timestamp(Instant.now())
                    .build();
            reschedulingHistoryRepository.save(history);
        }

        return dailyPlanRepository.save(plan);
    }

    /**
     * Find the earliest future day (up to 7 days out) with remaining capacity for the rescheduled task.
     */
    private LocalDate findNextAvailableDate(User user, LocalDate fromDate, int taskMinutes, int dailyCapacity) {
        for (int offset = 1; offset <= 7; offset++) {
            LocalDate candidate = fromDate.plusDays(offset);
            int alreadyPendingMinutes = pendingTaskRepository.findByUserAndIsResolvedFalseOrderByOriginalDateAsc(user).stream()
                    .filter(p -> candidate.equals(p.getCarriedToDate()))
                    .mapToInt(p -> p.getOriginalTask() != null ? p.getOriginalTask().getEstimatedMinutes() : 30)
                    .sum();
            if (alreadyPendingMinutes + taskMinutes <= dailyCapacity) {
                return candidate;
            }
        }
        return fromDate.plusDays(1);
    }

    @Transactional
    public DailyPlan recalculateDailyPlan(DailyPlan plan) {
        List<Task> tasks = taskRepository.findByDailyPlanOrderByCreatedAtAsc(plan);
        int totalMinutes = tasks.stream().mapToInt(Task::getEstimatedMinutes).sum();
        int completedMinutes = tasks.stream()
                .filter(t -> "COMPLETED".equalsIgnoreCase(t.getStatus()))
                .mapToInt(Task::getEstimatedMinutes)
                .sum();

        BigDecimal percentage = totalMinutes > 0
                ? BigDecimal.valueOf((double) completedMinutes / totalMinutes * 100.0).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        plan.setScheduledMinutes(totalMinutes);
        plan.setCompletedMinutes(completedMinutes);
        plan.setCompletionPercentage(percentage);

        if (percentage.compareTo(new BigDecimal("100.00")) >= 0) {
            plan.setStatus("COMPLETED");
        } else if (plan.isUnavailableDay()) {
            // Keep postponed/missed status
        } else {
            plan.setStatus("IN_PROGRESS");
        }

        return dailyPlanRepository.save(plan);
    }
}
