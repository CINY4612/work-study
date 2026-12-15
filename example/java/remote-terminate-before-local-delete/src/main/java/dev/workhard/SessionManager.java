package dev.workhard;

import java.util.HashMap;
import java.util.Map;

public class SessionManager {
    private final RemoteSessionServer remote;
    private final Map<String, String> sessions = new HashMap<>();

    public SessionManager(RemoteSessionServer remote) { this.remote = remote; }

    public void create(String id) {
        remote.open(id);          // 원격에 먼저 열고
        sessions.put(id, id);     // 로컬에 기록
    }

    /** 로컬 맵에서만 지운다. 원격은 모른다 (누수의 원인). */
    public void deleteLocalOnly(String id) { sessions.remove(id); }

    /** 원격 종료를 시도하고, 실패해도 로컬은 반드시 지운다. */
    public void delete(String id) {
        try {
            remote.terminate(id);
        } catch (RuntimeException e) {
            // best-effort: 원격 실패가 로컬 정리를 막지 않게 한다
        }
        sessions.remove(id);
    }

    public int localCount() { return sessions.size(); }
}
