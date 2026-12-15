package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class ParallelCallsTest {

    @Test
    void smallPoolCannotRunAllCallsTogether() {
        assertFalse(allRunTogether(2, 4));
        assertTrue(allRunTogether(4, 4));
    }

    @Test
    void queuedCallTimesOutWithoutRunning() {
        var release = new CountDownLatch(1);
        var secondRan = new AtomicBoolean();
        var pool = Executors.newFixedThreadPool(1);
        try {
            Supplier<Integer> slow = () -> {
                await(release, 5_000); // 유일한 스레드를 붙잡는다
                return 1;
            };
            Supplier<Integer> fast = () -> {
                secondRan.set(true);
                return 2;
            };
            List<Integer> result = ParallelCalls.callAll(List.of(slow, fast), pool, 0, Duration.ofMillis(200));

            assertEquals(List.of(0, 0), result);
            assertFalse(secondRan.get()); // 빠른 호출인데도 실행조차 못 했다
        } finally {
            release.countDown();
            pool.shutdown();
        }
    }

    // 모든 작업이 동시에 시작되어야만 true
    private static boolean allRunTogether(int threads, int tasks) {
        var started = new CountDownLatch(tasks);
        List<Supplier<Boolean>> calls = IntStream.range(0, tasks)
                .<Supplier<Boolean>>mapToObj(i -> () -> {
                    started.countDown();
                    return await(started, 500);
                })
                .toList();
        try (var pool = Executors.newFixedThreadPool(threads)) {
            return ParallelCalls.callAll(calls, pool, false, Duration.ofSeconds(5))
                    .stream().allMatch(Boolean::booleanValue);
        }
    }

    private static boolean await(CountDownLatch latch, long millis) {
        try {
            return latch.await(millis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
