package dev.workhard;

import java.util.HashSet;
import java.util.Set;
import java.util.function.LongSupplier;

// 할 일에 실제로 집중한 시간만 잰다
public final class FocusTimer {

    private final LongSupplier nanoClock; // 운영에서는 System::nanoTime
    private final Set<String> pauseReasons = new HashSet<>();
    private long accumulated;
    private long startedAt;

    public FocusTimer(LongSupplier nanoClock) {
        this.nanoClock = nanoClock;
        this.startedAt = nanoClock.getAsLong();
    }

    public void pause(String reason) {
        if (pauseReasons.isEmpty()) {
            accumulated += nanoClock.getAsLong() - startedAt;
        }
        pauseReasons.add(reason);
    }

    public void resume(String reason) {
        if (pauseReasons.remove(reason) && pauseReasons.isEmpty()) {
            startedAt = nanoClock.getAsLong();
        }
    }

    public long elapsedNanos() {
        long running = pauseReasons.isEmpty() ? nanoClock.getAsLong() - startedAt : 0;
        return accumulated + running;
    }
}
