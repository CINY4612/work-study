package dev.workhard;

import java.time.Duration;
import java.time.Instant;

/** 타이머 없이 저장된 시각으로 이용권 충전을 계산한다. */
public final class Recharge {
    public static final int MAX = 5;
    public static final Duration INTERVAL = Duration.ofMinutes(30);

    /** from: 충전 기준 시각 (가득 차 있으면 null) */
    public record State(int count, Instant from) {}

    public static State refresh(State s, Instant now) {
        if (s.count() >= MAX) return s;
        Duration elapsed = Duration.between(s.from(), now);
        if (elapsed.isNegative()) return s; // 시계가 뒤로 간 경우
        long gained = elapsed.dividedBy(INTERVAL);
        if (s.count() + gained >= MAX) return new State(MAX, null);
        // 사용한 간격만큼만 옮겨 자투리 시간을 보존한다
        return new State(s.count() + (int) gained, s.from().plus(INTERVAL.multipliedBy(gained)));
    }

    public static State use(State s, Instant now) {
        State cur = refresh(s, now);
        if (cur.count() == 0) throw new IllegalStateException("남은 횟수 없음");
        Instant from = cur.count() == MAX ? now : cur.from(); // 가득일 때만 새로 시작
        return new State(cur.count() - 1, from);
    }

    private Recharge() {}
}
