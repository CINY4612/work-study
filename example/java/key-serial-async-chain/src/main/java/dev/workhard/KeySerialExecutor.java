package dev.workhard;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** 같은 키의 작업은 제출 순서대로, 다른 키의 작업은 동시에 실행한다. */
public class KeySerialExecutor implements AutoCloseable {

    private final ExecutorService pool;
    // 키별 "마지막으로 제출된 작업"(꼬리)
    private final ConcurrentHashMap<String, CompletableFuture<Void>> tails = new ConcurrentHashMap<>();

    public KeySerialExecutor(int threads) {
        this.pool = Executors.newFixedThreadPool(threads);
    }

    public CompletableFuture<Void> submit(String key, Runnable task) {
        CompletableFuture<Void> next = tails.compute(key, (k, tail) -> {
            CompletableFuture<Void> prev =
                    tail == null ? CompletableFuture.completedFuture(null) : tail;
            // handleAsync: 앞 작업이 실패해도 이 작업은 실행된다
            return prev.handleAsync((r, e) -> {
                task.run();
                return null;
            }, pool);
        });
        // 꼬리가 그대로일 때만 제거 (뒤에 이어진 작업의 체인을 끊지 않는다)
        next.whenComplete((r, e) -> tails.remove(key, next));
        return next;
    }

    @Override
    public void close() {
        pool.shutdownNow();
    }
}
