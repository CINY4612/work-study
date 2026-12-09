package dev.workhard.failover;

import java.util.List;
import java.util.function.Function;

public final class Rejection {
    private Rejection() {}

    public static final int NO_FAILOVER = 486; // 어디로 가도 같은 결과
    public static final int FAILOVER = 503;    // 이 서버만의 문제

    public enum Failure { CONFIG_MISSING, UNKNOWN_GROUP, USER_DECLINED, BACKEND_UNREACHABLE, BACKEND_DROPPED }

    public static int codeFor(Failure f) {
        return switch (f) {
            case CONFIG_MISSING, UNKNOWN_GROUP, USER_DECLINED -> NO_FAILOVER;
            case BACKEND_UNREACHABLE, BACKEND_DROPPED -> FAILOVER;
        };
    }

    // 호출하는 쪽: 503이면 다음 서버, 그 외 실패면 바로 멈춘다. 시도한 서버 목록을 돌려준다
    public static List<String> dial(List<String> servers, Function<String, Integer> call) {
        var tried = new java.util.ArrayList<String>();
        for (String s : servers) {
            tried.add(s);
            int code = call.apply(s);
            if (code != FAILOVER) break; // 200 또는 486 → 더 넘기지 않음
        }
        return tried;
    }

    // 직접 끊은 것과 예상치 못한 끊김을 구분하는 연결
    public static class Connection {
        private boolean connected = true;
        private Integer rejectedWith;
        public void close() { connected = false; onDisconnected(); } // 플래그를 먼저 내린다
        public void onDisconnected() {
            if (connected) rejectedWith = codeFor(Failure.BACKEND_DROPPED); // 의도하지 않은 끊김만
        }
        public Integer rejectedWith() { return rejectedWith; }
    }
}
