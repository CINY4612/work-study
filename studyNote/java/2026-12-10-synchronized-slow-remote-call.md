<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [synchronized, monitor-lock, concurrency, blocking]
date: 2026-12-10
example: example/java/synchronized-slow-remote-call
status: auto
-->

# synchronized 메서드 안의 느린 원격 호출

> [!NOTE]
> 같은 객체의 synchronized 메서드들은 락 하나를 나눠 쓰므로, 그 안에서 느린 원격 호출을 하면 다른 메서드도 모두 기다린다.

> [!WARNING]
> **헷갈린 점** · 공유 상태를 건드리지 않는 읽기 전용 처리라면 락을 빼고, 꼭 필요하면 원격 호출은 락 밖에서 한다.

## 📖 자세히

### 왜 다른 요청까지 막힐까
`synchronized` 인스턴스 메서드는 그 객체(`this`)의 모니터 락(monitor lock, 한 번에 한 스레드만 쥘 수 있는 객체별 잠금)을 잡는다. 메시지 처리기처럼 객체 하나를 모든 사용자가 같이 쓰면, 한 스레드가 synchronized 메서드 안에서 1.5초짜리 원격 호출을 기다리는 동안 다른 synchronized 메서드(채팅, 상태 변경 등)도 전부 줄을 선다. 메서드 이름이 달라도 락은 같기 때문이다.

```java
public synchronized int dashboardLocked() throws InterruptedException {
    return remote.fetchClusterTotal(); // 느린 호출 동안 this 락을 쥐고 있다
}
public int dashboardUnlocked() throws InterruptedException {
    return remote.fetchClusterTotal(); // 읽기만 하므로 락이 필요 없다
}
public synchronized int chat() { return ++handled; } // 공유 상태를 바꾸므로 락 필요
```

### 고르는 기준
- 메서드가 공유 가변 상태를 건드리지 않고 읽기만 하면 락을 뺀다.
- 공유 상태도 바꿔야 하면 원격 호출은 락 밖에서 끝낸다. 그 결과를 반영하는 짧은 구간만 `synchronized` 블록으로 감싼다.

## 🔎 더 공부할 것

- synchronized 블록과 락 범위 줄이기 - 메서드 전체 대신 필요한 줄만 잠그기
- java.util.concurrent.locks.ReentrantLock - tryLock 타임아웃으로 무한 대기 피하기
- https://docs.oracle.com/javase/tutorial/essential/concurrency/syncmeth.html - synchronized 메서드 공식 튜토리얼

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#synchronized` `#monitor-lock` `#concurrency` `#blocking` | 2026-12-10 | [예제 보기](../../example/java/synchronized-slow-remote-call) |
