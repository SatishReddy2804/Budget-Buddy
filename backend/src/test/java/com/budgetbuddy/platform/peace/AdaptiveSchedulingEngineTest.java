package com.budgetbuddy.platform.peace;

import com.budgetbuddy.platform.peace.dto.MissedDayRequest;
import com.budgetbuddy.platform.peace.engine.AdaptiveSchedulingEngine;
import com.budgetbuddy.platform.peace.model.DailyPlan;
import com.budgetbuddy.platform.peace.model.PendingTask;
import com.budgetbuddy.platform.peace.model.Task;
import com.budgetbuddy.platform.peace.repository.*;
import com.budgetbuddy.platform.user.model.User;
import com.budgetbuddy.platform.user.model.UserProfile;
import com.budgetbuddy.platform.user.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdaptiveSchedulingEngineTest {

    @Mock private DailyPlanRepository dailyPlanRepository;
    @Mock private TaskRepository taskRepository;
    @Mock private PendingTaskRepository pendingTaskRepository;
    @Mock private ReschedulingHistoryRepository reschedulingHistoryRepository;
    @Mock private UserProfileRepository userProfileRepository;
    @Mock private RoadmapMilestoneRepository milestoneRepository;

    private AdaptiveSchedulingEngine engine;

    @BeforeEach
    void setUp() {
        engine = new AdaptiveSchedulingEngine(
                dailyPlanRepository,
                taskRepository,
                pendingTaskRepository,
                reschedulingHistoryRepository,
                userProfileRepository,
                milestoneRepository
        );
    }

    @Test
    @DisplayName("Should respect user's actual dailyAvailableHours instead of hardcoding 240 minutes")
    void shouldUseUserDailyAvailableHours() {
        User user = User.builder().id(1L).email("u@test.com").build();
        UserProfile profile = UserProfile.builder()
                .user(user)
                .dailyAvailableHours(new BigDecimal("2.0")) // 120 mins
                .skillsToLearn("Spring Boot")
                .build();

        when(userProfileRepository.findByUser(user)).thenReturn(Optional.of(profile));
        when(dailyPlanRepository.save(any(DailyPlan.class))).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
        when(taskRepository.findByDailyPlanOrderByCreatedAtAsc(any(DailyPlan.class))).thenAnswer(inv -> {
            DailyPlan p = inv.getArgument(0);
            return p.getTasks() != null ? p.getTasks() : List.of();
        });

        DailyPlan plan = engine.createNewDailyPlan(user, LocalDate.now(), null);

        assertEquals(120, plan.getTotalAvailableMinutes());
        int sumMinutes = plan.getTasks().stream().mapToInt(Task::getEstimatedMinutes).sum();
        assertEquals(120, sumMinutes);
    }

    @Test
    @DisplayName("Should not create duplicate PendingTask records on repeated missed-day requests and should preserve completed tasks")
    void shouldPreventDuplicatePendingTasksAndPreserveCompleted() {
        User user = User.builder().id(1L).email("u@test.com").build();
        LocalDate today = LocalDate.now();

        Task completedTask = Task.builder().id(10L).user(user).title("Done").status("COMPLETED").estimatedMinutes(30).build();
        Task openTask = Task.builder().id(11L).user(user).title("Open").status("NOT_STARTED").estimatedMinutes(30).carryForwardCount(0).build();

        DailyPlan plan = DailyPlan.builder()
                .id(100L)
                .user(user)
                .planDate(today)
                .totalAvailableMinutes(120)
                .tasks(new ArrayList<>(List.of(completedTask, openTask)))
                .build();

        when(dailyPlanRepository.findByUserAndPlanDate(user, today)).thenReturn(Optional.of(plan));
        when(taskRepository.findByDailyPlanOrderByCreatedAtAsc(plan)).thenReturn(List.of(completedTask, openTask));
        when(userProfileRepository.findByUser(user)).thenReturn(Optional.empty());
        when(dailyPlanRepository.save(any(DailyPlan.class))).thenAnswer(inv -> inv.getArgument(0));

        // First call: openTask is not yet pending
        when(pendingTaskRepository.findByOriginalTaskIdAndIsResolvedFalse(11L))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(PendingTask.builder().id(1L).originalTask(openTask).build()));
        when(pendingTaskRepository.findByUserAndIsResolvedFalseOrderByOriginalDateAsc(user)).thenReturn(List.of());

        MissedDayRequest req = MissedDayRequest.builder().date(today).reasonCategory("HEALTH").build();
        engine.handleMissedOrUnavailableDay(user, req);
        // Second repeated call on same day
        engine.handleMissedOrUnavailableDay(user, req);

        // PendingTask should only be saved ONCE, and completedTask should remain COMPLETED
        verify(pendingTaskRepository, times(1)).save(any(PendingTask.class));
        assertEquals("COMPLETED", completedTask.getStatus());
        assertEquals("RESCHEDULED", openTask.getStatus());
    }
}
