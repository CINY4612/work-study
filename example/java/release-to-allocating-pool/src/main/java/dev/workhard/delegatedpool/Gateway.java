package dev.workhard.delegatedpool;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/** 자기 풀을 관리하고, 비면 상대 게이트웨이에서 위임받는다. */
public class Gateway {

    private record Lease(Gateway owner, int port) {}

    private final Deque<Integer> free = new ArrayDeque<>();
    private final Map<String, Lease> leases = new HashMap<>(); // 방 ID -> 받은 곳 기록
    private Gateway peer;

    public Gateway(List<Integer> ports) {
        free.addAll(ports);
    }

    public void setPeer(Gateway peer) {
        this.peer = peer;
    }

    public int freeCount() {
        return free.size();
    }

    private Integer takeLocal() {
        return free.pollFirst();
    }

    public OptionalInt allocate(String room) {
        Integer port = takeLocal();
        Gateway owner = this;
        if (port == null && peer != null) { // 내 풀이 비면 상대에게 위임
            port = peer.takeLocal();
            owner = peer;
        }
        if (port == null) {
            return OptionalInt.empty();
        }
        leases.put(room, new Lease(owner, port)); // 어느 풀에서 받았는지 기록
        return OptionalInt.of(port);
    }

    /** 호출자는 항상 내 쪽으로 반납한다. 실제 반납처는 기록으로 정한다. */
    public void release(String room) {
        Lease lease = leases.remove(room);
        if (lease != null) {
            lease.owner.free.addFirst(lease.port);
        }
    }
}
