package dev.workhard;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public final class ParallelCalls {
    private ParallelCalls() {
    }

    public static <T> List<T> callAll(List<Supplier<T>> calls, Executor executor, T fallback, Duration timeout) {
        // 먼저 전부 시작한 뒤에 join 해야 병렬이 된다
        List<CompletableFuture<T>> futures = calls.stream()
                .map(call -> CompletableFuture.supplyAsync(call, executor)
                        .completeOnTimeout(fallback, timeout.toMillis(), TimeUnit.MILLISECONDS))
                .toList();
        return futures.stream().map(CompletableFuture::join).toList();
    }
}
