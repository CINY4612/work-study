package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;

class FocusTimerTest {

    private final AtomicLong now = new AtomicLong(1_000); // 가짜 시계

    @Test
    void pausedTimeIsExcluded() {
        FocusTimer timer = new FocusTimer(now::get);
        now.addAndGet(10);
        timer.pause("menu");
        now.addAndGet(500); // 멈춘 동안
        timer.resume("menu");
        now.addAndGet(5);

        assertEquals(15, timer.elapsedNanos());
    }

    @Test
    void staysPausedUntilEveryReasonIsReleased() {
        FocusTimer timer = new FocusTimer(now::get);
        timer.pause("menu");
        timer.pause("dialog");
        timer.resume("dialog"); // 메뉴가 아직 열려 있다
        now.addAndGet(100);

        assertEquals(0, timer.elapsedNanos());
    }
}
