package dev.workhard;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** 세션 -> 사용자 맵. 사용자의 마지막 세션이 닫힐 때만 삭제 대상을 돌려준다. */
public class AgentSessionRegistry {

    private final Map<String, String> sessionToAgent = new HashMap<>();

    public synchronized void open(String sessionId, String agentId) {
        sessionToAgent.put(sessionId, agentId);
    }

    /** 삭제해야 하면 사용자 ID, 아니면 empty. */
    public synchronized Optional<String> close(String sessionId) {
        String agent = sessionToAgent.remove(sessionId);
        if (agent == null) {
            return Optional.empty(); // 등록된 적 없는 세션
        }
        boolean remains = sessionToAgent.containsValue(agent); // 다른 탭이 남았나
        return remains ? Optional.empty() : Optional.of(agent);
    }
}
