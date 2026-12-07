package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.notify.Mailer;
import tomato.tasks.Task;
import tomato.tasks.TaskService;
import tomato.tasks.TaskView;

@DisplayName("목록 화면용 할 일 (기한 지남 표시)")
class TaskViewTest {

    final LocalDateTime morning = LocalDateTime.of(2026, 12, 7, 9, 0); // 2026-12-07 09:00

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
        Mailer.clearOutbox();
    }

    // ── 재현 테스트: 목록의 overdue 는 마감일 다음 날부터 true 다 ──

    @Test
    @DisplayName("마감일이 오늘이면 overdue 가 false 다")
    void dueTodayIsNotOverdue() {
        Task task = TaskService.createTask("배포 체크리스트 점검", "2026-12-07");
        TaskView view = TaskView.of(task, morning);
        assertEquals(0, view.daysLeft());
        assertFalse(view.overdue());
    }

    @Test
    @DisplayName("마감일이 어제 · 오늘 · 내일인 할 일 중 어제 것만 overdue 다")
    void onlyYesterdayIsOverdue() {
        Task yesterday = TaskService.createTask("어제 마감", "2026-12-06");
        Task today = TaskService.createTask("오늘 마감", "2026-12-07");
        Task tomorrow = TaskService.createTask("내일 마감", "2026-12-08");
        assertTrue(TaskView.of(yesterday, morning).overdue());
        assertFalse(TaskView.of(today, morning).overdue());
        assertFalse(TaskView.of(tomorrow, morning).overdue());
    }

    // ── 경곗값 보호: 수정 전에도 통과해야 한다 ──

    @Test
    @DisplayName("끝낸 할 일은 마감일이 지나도 overdue 가 아니다")
    void doneTaskIsNeverOverdue() {
        Task task = TaskService.createTask("끝낸 일", "2026-12-06");
        TaskService.updateStatus(task.getId(), "done");
        assertFalse(TaskView.of(task, morning).overdue());
    }
}
