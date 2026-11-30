package dev.workhard;

// 2노드 구성에서 기준점(witness) 관찰 결과로 다음 행동을 정한다.
public class FailoverDecider {

    public enum Action { NONE, SELF_FENCE, PROMOTE }

    private final long selfFenceAfterMs;
    private final long promoteAfterMs;

    public FailoverDecider(long selfFenceAfterMs, long promoteAfterMs) {
        // 자기 차단이 승격보다 먼저여야 Primary 2개인 순간을 피한다
        if (selfFenceAfterMs >= promoteAfterMs) {
            throw new IllegalArgumentException("selfFence must be shorter than promote");
        }
        this.selfFenceAfterMs = selfFenceAfterMs;
        this.promoteAfterMs = promoteAfterMs;
    }

    public Action decide(long peerDownMs, long witnessLostMs, boolean anyWitnessReachable) {
        // 기준점이 전부 안 닿으면 내가 고립된 것: 승격이 아니라 차단
        if (!anyWitnessReachable && witnessLostMs >= selfFenceAfterMs) {
            return Action.SELF_FENCE;
        }
        // 기준점은 보이는데 상대만 오래 무응답이면 상대 장애
        if (anyWitnessReachable && peerDownMs >= promoteAfterMs) {
            return Action.PROMOTE;
        }
        return Action.NONE;
    }
}
