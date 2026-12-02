package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class KeySerialExecutorTest {

    private final KeySerialExecutor exec = new KeySerialExecutor(4);

    @AfterEach
    void tearDown() {
        exec.close();
    }

    private static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    void sameKeyKeepsSubmitOrder() {
        List<Integer> done = Collections.synchronizedList(new ArrayList<>());
        CompletableFuture<Void> last = null;
        for (int i = 0; i < 5; i++) {
            int n = i;
            // 먼저 낸 작업일수록 오래 걸리게 해서, 직렬이 아니면 순서가 뒤집힌다
            last = exec.submit("agent-1", () -> {
                sleep((5 - n) * 20L);
                done.add(n);
            });
        }
        last.join();
        assertEquals(List.of(0, 1, 2, 3, 4), done);
    }

    @Test
    void slowKeyDoesNotBlockOtherKeys() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        CompletableFuture<Void> slow = exec.submit("slow", () -> {
            try {
                release.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        CompletableFuture<Void> fast = exec.submit("fast", () -> { });

        fast.get(2, TimeUnit.SECONDS); // 같은 스레드에 묶였다면 여기서 타임아웃
        assertFalse(slow.isDone());

        release.countDown();
        slow.join();
    }

    @Test
    void failureDoesNotBreakTheChain() {
        CompletableFuture<Void> first = exec.submit("k", () -> {
            throw new IllegalStateException("boom");
        });
        AtomicBoolean ran = new AtomicBoolean();
        exec.submit("k", () -> ran.set(true)).join();

        assertTrue(first.isCompletedExceptionally());
        assertTrue(ran.get()); // 앞 작업이 실패해도 뒤 작업은 실행된다
    }
}
