package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class AgentSessionRegistryTest {

    @Test
    void closingOneOfTwoTabsKeepsRegistration() {
        AgentSessionRegistry r = new AgentSessionRegistry();
        r.open("s1", "kim");
        r.open("s2", "kim");
        assertTrue(r.close("s2").isEmpty());
    }

    @Test
    void closingLastTabReturnsAgentToDelete() {
        AgentSessionRegistry r = new AgentSessionRegistry();
        r.open("s1", "kim");
        r.open("s2", "kim");
        r.close("s1");
        assertEquals(Optional.of("kim"), r.close("s2"));
    }

    @Test
    void unknownSessionIsIgnored() {
        AgentSessionRegistry r = new AgentSessionRegistry();
        assertTrue(r.close("customer-session").isEmpty());
    }

    @Test
    void otherAgentsSessionsDoNotCount() {
        AgentSessionRegistry r = new AgentSessionRegistry();
        r.open("s1", "kim");
        r.open("s2", "lee");
        assertEquals(Optional.of("kim"), r.close("s1"));
    }
}
