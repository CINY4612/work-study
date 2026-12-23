package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.workhard.Failover.Reply;
import org.junit.jupiter.api.Test;

class FailoverTest {
    @Test
    void retriesWhenBodySaysFailureEvenWithStatus200() {
        Reply full = new Reply(200, "NO_CAPACITY", null);
        Reply backup = new Reply(200, "OK", "https://backup.example.com");

        Reply result = Failover.call(() -> full, () -> backup);

        assertEquals(backup, result);
    }

    @Test
    void keepsPrimaryWhenBothChecksPass() {
        Reply primary = new Reply(200, "OK", "https://main.example.com");

        Reply result = Failover.call(() -> primary, () -> {
            throw new AssertionError("예비 서버를 호출하면 안 된다");
        });

        assertEquals(primary, result);
    }
}
