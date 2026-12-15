package dev.workhard;

import java.util.HashMap;
import java.util.Map;

/** 모든 노드가 공유하는 저장소를 흉내낸다. synchronized가 DB의 행 잠금 역할을 한다. */
public class SlotRegistry {
    private final int max;
    private final Map<String, String> ownerByJob = new HashMap<>();

    public SlotRegistry(int max) {
        this.max = max;
    }

    // 확인과 등록을 한 덩어리로 실행해야 한도를 넘지 않는다
    public synchronized boolean tryAcquire(String jobId, String nodeId) {
        if (ownerByJob.containsKey(jobId)) {
            return true; // 재시도해도 두 번 세지 않는다
        }
        if (ownerByJob.size() >= max) {
            return false;
        }
        ownerByJob.put(jobId, nodeId);
        return true;
    }

    public synchronized void release(String jobId) {
        ownerByJob.remove(jobId);
    }

    // 장애 노드가 잡고 있던 자리를 모두 반납
    public synchronized void releaseNode(String nodeId) {
        ownerByJob.values().removeIf(nodeId::equals);
    }

    public synchronized int count() {
        return ownerByJob.size();
    }
}
