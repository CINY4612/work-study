package dev.workhard.lock;

/** 모든 사용자가 함께 쓰는 메시지 처리기 (객체 하나 = 모니터 락 하나). */
public class MessageHandler {

    /** 다른 서버에 합계를 묻는 느린 원격 호출 */
    @FunctionalInterface
    public interface RemoteClient {
        int fetchClusterTotal() throws InterruptedException;
    }

    private final RemoteClient remote;
    private int handled; // 공유 가변 상태 -> 락으로 보호

    public MessageHandler(RemoteClient remote) {
        this.remote = remote;
    }

    /** 나쁜 예: 느린 호출 동안 this 락을 쥐고 있어 chat()까지 막힌다. */
    public synchronized int dashboardLocked() throws InterruptedException {
        return remote.fetchClusterTotal();
    }

    /** 좋은 예: 공유 상태를 건드리지 않는 읽기라 락이 필요 없다. */
    public int dashboardUnlocked() throws InterruptedException {
        return remote.fetchClusterTotal();
    }

    /** 다른 사용자의 메시지 처리. 공유 상태를 바꾸므로 synchronized. */
    public synchronized int chat() {
        return ++handled;
    }
}
