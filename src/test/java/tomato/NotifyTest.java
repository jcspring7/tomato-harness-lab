package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.notify.Mail;
import tomato.notify.Mailer;
import tomato.notify.NotifyService;
import tomato.tasks.Task;
import tomato.tasks.TaskService;

@DisplayName("기한 지남 메일")
class NotifyTest {

    final LocalDateTime morning = LocalDateTime.of(2026, 12, 7, 9, 0); // 2026-12-07 09:00

    @BeforeEach
    void setUp() {
        TaskService.resetTasks();
        Mailer.clearOutbox();
    }

    @Test
    @DisplayName("기한이 지난 할 일마다 메일 1통")
    void oneMailPerOverdueTask() {
        TaskService.createTask("회의록 정리", "2026-12-01");
        List<Mail> mails = NotifyService.buildOverdueNotices(TaskService.listTasks(), LocalDateTime.of(2026, 12, 7, 9, 0));
        assertEquals(1, mails.size());
        assertEquals("[기한 지남] 회의록 정리", mails.get(0).subject());
    }

    // ── 재현 테스트: 마감일 당일에는 「기한 지남」 메일을 보내지 않는다 ──

    @Test
    @DisplayName("마감일이 오늘이면 기한 지남 메일을 만들지 않는다")
    void noOverdueMailOnDueDay() {
        TaskService.createTask("배포 체크리스트 점검", "2026-12-07");
        List<Mail> mails = NotifyService.buildOverdueNotices(TaskService.listTasks(), morning);
        assertEquals(0, mails.size());
    }

    @Test
    @DisplayName("마감일이 어제 · 오늘 · 내일이면 어제 것만 메일을 만든다")
    void onlyYesterdayGetsOverdueMail() {
        TaskService.createTask("어제 마감", "2026-12-06");
        TaskService.createTask("오늘 마감", "2026-12-07");
        TaskService.createTask("내일 마감", "2026-12-08");
        List<Mail> mails = NotifyService.buildOverdueNotices(TaskService.listTasks(), morning);
        assertEquals(1, mails.size());
        assertEquals("[기한 지남] 어제 마감", mails.get(0).subject());
    }

    @Test
    @DisplayName("매일 아침 발송에서 마감 당일 할 일은 마감 알림 1통만 간다")
    void dailyNotifySendsOnlyReminderOnDueDay() {
        TaskService.createTask("배포 체크리스트 점검", "2026-12-07");
        Mailer.clearOutbox(); // 할 일을 만들 때 쌓인 메일은 비운다
        List<Mail> mails = NotifyService.runDailyNotify(morning);
        assertEquals(1, mails.size());
        assertEquals("[마감 알림] 배포 체크리스트 점검", mails.get(0).subject());
        assertEquals(1, Mailer.sentMails().size());
    }

    // ── 경곗값 보호: 수정 전에도 통과해야 한다 (영향 없음 확인) ──

    @Test
    @DisplayName("마감 알림은 마감 당일 할 일에만 간다")
    void reminderIsForDueDay() {
        Task today = TaskService.createTask("오늘 마감", "2026-12-07");
        Task tomorrow = TaskService.createTask("내일 마감", "2026-12-08");
        assertTrue(NotifyService.shouldRemind(today, morning));
        assertFalse(NotifyService.shouldRemind(tomorrow, morning));
    }
}
