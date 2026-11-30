package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.workhard.FailoverDecider.Action;
import org.junit.jupiter.api.Test;

class FailoverDeciderTest {

    private final FailoverDecider decider = new FailoverDecider(5_000, 10_000);

    @Test
    void isolatedNodeFencesItselfInsteadOfPromoting() {
        // 기준점 전부 불통 6초: 상대가 안 보여도 승격하면 안 된다
        assertEquals(Action.SELF_FENCE, decider.decide(60_000, 6_000, false));
    }

    @Test
    void peerDeadWithWitnessReachablePromotesOnlyAfterThreshold() {
        assertEquals(Action.NONE, decider.decide(9_000, 0, true));
        assertEquals(Action.PROMOTE, decider.decide(10_000, 0, true));
    }

    @Test
    void waitsBeforeFencingToAvoidFlapping() {
        // 기준점이 잠깐 안 닿은 정도로는 아직 아무것도 하지 않는다
        assertEquals(Action.NONE, decider.decide(0, 3_000, false));
    }

    @Test
    void rejectsFenceTimeNotShorterThanPromoteTime() {
        assertThrows(IllegalArgumentException.class, () -> new FailoverDecider(10_000, 10_000));
    }
}
