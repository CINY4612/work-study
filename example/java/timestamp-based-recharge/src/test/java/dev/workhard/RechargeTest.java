package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.workhard.Recharge.State;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class RechargeTest {
    private final Instant start = Instant.parse("2026-01-01T10:00:00Z");

    private Instant after(int minutes) {
        return start.plus(Duration.ofMinutes(minutes));
    }

    @Test
    void keepsLeftoverTime() {
        State s = Recharge.refresh(new State(2, start), after(45));
        assertEquals(new State(3, after(30)), s); // 남은 15분 유지
        assertEquals(4, Recharge.refresh(s, after(60)).count());
    }

    @Test
    void stopsAtMax() {
        assertEquals(new State(5, null), Recharge.refresh(new State(1, start), after(600)));
    }

    @Test
    void usingAgainDoesNotResetCountdown() {
        State first = Recharge.use(new State(5, null), start);
        State second = Recharge.use(first, after(20));
        assertEquals(new State(3, start), second);
    }

    @Test
    void clockRollbackAndEmpty() {
        State empty = new State(0, start);
        assertEquals(empty, Recharge.refresh(empty, after(-90)));
        assertThrows(IllegalStateException.class, () -> Recharge.use(empty, after(10)));
    }
}
