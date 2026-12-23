package dev.workhard;

import java.util.function.Supplier;

public final class Failover {
    public record Reply(int status, String code, String url) {
        public boolean ok() {
            return status == 200 && "OK".equals(code); // 전송 결과와 업무 결과를 모두 확인
        }
    }

    private Failover() {}

    public static Reply call(Supplier<Reply> primary, Supplier<Reply> secondary) {
        Reply reply = primary.get();
        return reply.ok() ? reply : secondary.get();
    }
}
