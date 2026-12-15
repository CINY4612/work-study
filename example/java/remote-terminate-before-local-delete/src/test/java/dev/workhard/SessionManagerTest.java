package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class SessionManagerTest {

    @Test
    void 로컬만_지우면_원격_세션이_남는다() {
        RemoteSessionServer remote = new RemoteSessionServer();
        SessionManager m = new SessionManager(remote);
        m.create("s1");

        m.deleteLocalOnly("s1");

        assertEquals(0, m.localCount());
        assertEquals(1, remote.openCount()); // 누수
    }

    @Test
    void 원격_종료를_먼저_보내면_양쪽_모두_정리된다() {
        RemoteSessionServer remote = new RemoteSessionServer();
        SessionManager m = new SessionManager(remote);
        m.create("s1");

        m.delete("s1");

        assertEquals(0, m.localCount());
        assertEquals(0, remote.openCount());
    }

    @Test
    void 원격이_죽어도_로컬은_지워진다() {
        RemoteSessionServer remote = new RemoteSessionServer();
        SessionManager m = new SessionManager(remote);
        m.create("s1");
        remote.setDown(true);

        m.delete("s1"); // 예외 없이 끝나야 한다

        assertEquals(0, m.localCount());
    }
}
