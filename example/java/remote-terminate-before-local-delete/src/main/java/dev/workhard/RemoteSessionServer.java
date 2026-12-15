package dev.workhard;

import java.util.HashSet;
import java.util.Set;

/** 원격 서버를 흉내 낸 가짜. 열린 세션을 스스로 기억한다. */
public class RemoteSessionServer {
    private final Set<String> open = new HashSet<>();
    private boolean down = false;

    public void open(String id) { open.add(id); }

    public void terminate(String id) {
        if (down) throw new IllegalStateException("remote down");
        open.remove(id);
    }

    public int openCount() { return open.size(); }
    public void setDown(boolean down) { this.down = down; }
}
