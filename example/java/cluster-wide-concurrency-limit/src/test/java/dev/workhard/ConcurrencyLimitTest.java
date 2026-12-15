package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.Executors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ConcurrencyLimitTest {

    @Test
    void perNodeCheckAllowsMaxTimesNodeCount() {
        NodeLimiter a = new NodeLimiter(2);
        NodeLimiter b = new NodeLimiter(2);
        for (int i = 0; i < 5; i++) {
            a.tryStart("a" + i);
            b.tryStart("b" + i);
        }
        assertEquals(4, a.count() + b.count()); // 한도는 2였다
    }

    @Test
    void sumThenStartCanExceedLimit() {
        NodeLimiter a = new NodeLimiter(10);
        NodeLimiter b = new NodeLimiter(10);
        int max = 1;
        // 두 요청이 모두 생성 전에 합계를 읽은 상황
        int seenByA = a.count() + b.count();
        int seenByB = a.count() + b.count();
        if (seenByA < max) a.tryStart("job-1");
        if (seenByB < max) b.tryStart("job-2");
        assertEquals(2, a.count() + b.count());
    }

    @Test
    void atomicAcquireNeverExceedsLimit() {
        SlotRegistry registry = new SlotRegistry(3);
        try (var pool = Executors.newFixedThreadPool(8)) {
            IntStream.range(0, 100)
                    .forEach(i -> pool.submit(() -> registry.tryAcquire("job-" + i, "node-1")));
        } // close()가 모든 작업이 끝날 때까지 기다린다
        assertEquals(3, registry.count());
    }

    @Test
    void releasingDeadNodeFreesSlots() {
        SlotRegistry registry = new SlotRegistry(1);
        assertTrue(registry.tryAcquire("job-1", "node-1"));
        assertFalse(registry.tryAcquire("job-2", "node-2"));

        registry.releaseNode("node-1");

        assertTrue(registry.tryAcquire("job-2", "node-2"));
    }
}
