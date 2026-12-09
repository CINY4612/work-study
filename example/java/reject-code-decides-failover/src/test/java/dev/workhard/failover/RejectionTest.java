package dev.workhard.failover;

import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.workhard.failover.Rejection.*;
import static org.junit.jupiter.api.Assertions.*;

class RejectionTest {
    @Test
    void configProblemStopsAtFirstServer() {
        var tried = dial(List.of("a", "b"), s -> codeFor(Failure.CONFIG_MISSING));
        assertEquals(List.of("a"), tried); // b로 넘겨도 소용없으니 바로 끝
    }

    @Test
    void backendOutageMovesToNextServer() {
        var tried = dial(List.of("a", "b"), s -> s.equals("a") ? codeFor(Failure.BACKEND_UNREACHABLE) : 200);
        assertEquals(List.of("a", "b"), tried);
    }

    @Test
    void onlyUnexpectedDisconnectRejects() {
        var closedByUs = new Connection();
        closedByUs.close();
        assertNull(closedByUs.rejectedWith());

        var dropped = new Connection();
        dropped.onDisconnected();
        assertEquals(FAILOVER, dropped.rejectedWith());
    }
}
