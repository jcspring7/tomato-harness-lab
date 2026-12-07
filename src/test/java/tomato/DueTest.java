package tomato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tomato.tasks.Due;

@DisplayName("기한 지남")
class DueTest {

    final LocalDateTime morning = LocalDateTime.of(2026, 12, 7, 9, 0); // 2026-12-07 09:00

    @Test
    @DisplayName("마감일이 어제면 기한 지남")
    void yesterdayIsOverdue() {
        assertTrue(Due.isOverdue("2026-12-06", morning));
    }

    @Test
    @DisplayName("마감일이 내일이면 기한 지남이 아니다")
    void tomorrowIsNotOverdue() {
        assertFalse(Due.isOverdue("2026-12-08", morning));
    }

    // ── 재현 테스트: 마감일 당일은 시각과 관계없이 기한 지남이 아니다 (수정 전에는 0시 정각 이후 모두 실패) ──

    @Test
    @DisplayName("마감일이 오늘이면 오전 9시에도 기한 지남이 아니다")
    void todayIsNotOverdueInMorning() {
        assertFalse(Due.isOverdue("2026-12-07", morning));
    }

    @Test
    @DisplayName("마감일이 오늘이면 0시 1분에도 기한 지남이 아니다")
    void todayIsNotOverdueJustAfterMidnight() {
        assertFalse(Due.isOverdue("2026-12-07", LocalDateTime.of(2026, 12, 7, 0, 1)));
    }

    @Test
    @DisplayName("마감일이 오늘이면 23시 59분에도 기한 지남이 아니다")
    void todayIsNotOverdueAtEndOfDay() {
        assertFalse(Due.isOverdue("2026-12-07", LocalDateTime.of(2026, 12, 7, 23, 59)));
    }

    // ── 경곗값 보호: 수정 전에도 통과하고, 수정 뒤에도 통과해야 한다 ──

    @Test
    @DisplayName("마감일이 오늘이면 0시 정각에도 기한 지남이 아니다")
    void todayIsNotOverdueAtMidnight() {
        assertFalse(Due.isOverdue("2026-12-07", LocalDateTime.of(2026, 12, 7, 0, 0)));
    }

    @Test
    @DisplayName("마감일 다음 날 0시부터 기한 지남이다")
    void overdueFromNextDayMidnight() {
        assertTrue(Due.isOverdue("2026-12-07", LocalDateTime.of(2026, 12, 8, 0, 0)));
    }

    @Test
    @DisplayName("마감일 다음 날 오전 9시에도 기한 지남이다")
    void overdueOnNextDayMorning() {
        assertTrue(Due.isOverdue("2026-12-07", LocalDateTime.of(2026, 12, 8, 9, 0)));
    }

    @Test
    @DisplayName("남은 날 수는 시각과 관계없이 오늘이 마감이면 0이다 (영향 없음 확인)")
    void daysUntilDueIsZeroOnDueDay() {
        assertEquals(0, Due.daysUntilDue("2026-12-07", morning));
    }
}
