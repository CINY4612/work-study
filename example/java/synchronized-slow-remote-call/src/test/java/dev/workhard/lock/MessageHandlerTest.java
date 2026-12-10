package dev.workhard.lock;

import static java.util.concurrent.TimeUnit.MILLISECONDS;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeoutException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class MessageHandlerTest {

    private final ExecutorService pool = Executors.newFixedThreadPool(2);
    private final CountDownLatch entered = new CountDownLatch(1); // 원격 호출에 들어갔다는 신호
    private final CountDownLatch release = new CountDownLatch(1); // 원격 응답을 풀어 주는 스위치
    private final MessageHandler handler = new MessageHandler(() -> {
        entered.countDown();
        release.await(); // 원격 서버가 느린 상황을 흉내낸다
        return 42;
    });

    @AfterEach
    void tearDown() {
        release.countDown();
        pool.shutdownNow();
    }

    @Test
    void lockedSlowCallBlocksOtherMessages() throws Exception {
        Callable<Integer> dashboard = handler::dashboardLocked;
        Callable<Integer> chat = handler::chat;

        Future<Integer> dash = pool.submit(dashboard);
        assertTrue(entered.await(1, SECONDS));
        Future<Integer> chatResult = pool.submit(chat);

        // 대시보드가 락을 쥐고 원격 응답을 기다리는 동안 chat()은 들어가지 못한다
        assertThrows(TimeoutException.class, () -> chatResult.get(200, MILLISECONDS));

        release.countDown();
        assertEquals(1, chatResult.get(1, SECONDS));
        assertEquals(42, dash.get(1, SECONDS));
    }

    @Test
    void unlockedReadDoesNotBlockOtherMessages() throws Exception {
        Callable<Integer> dashboard = handler::dashboardUnlocked;
        Callable<Integer> chat = handler::chat;

        Future<Integer> dash = pool.submit(dashboard);
        assertTrue(entered.await(1, SECONDS));

        // 원격 호출이 아직 끝나지 않았어도 chat()은 바로 처리된다
        assertEquals(1, pool.submit(chat).get(1, SECONDS));

        release.countDown();
        assertEquals(42, dash.get(1, SECONDS));
    }
}
