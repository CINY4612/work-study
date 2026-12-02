<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [CompletableFuture, concurrency, ordering, executor]
date: 2026-12-02
example: example/java/key-serial-async-chain
status: auto
-->

# 키별 직렬 비동기 처리 개념 정리

> [!NOTE]
> 같은 키(사용자)의 작업은 CompletableFuture 체인으로 순서대로, 다른 키는 스레드 풀에서 동시에 실행해 순서와 처리량을 함께 잡는다.

> [!WARNING]
> **헷갈린 점** · 키마다 스레드를 고정하거나 락을 쓰면 느린 키 하나가 같은 스레드의 다른 키까지 막는다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
**키별 직렬 실행**은 "같은 키의 작업은 제출한 순서대로 하나씩, 서로 다른 키의 작업은 동시에" 돌리는 방식입니다.
등록 → 삭제처럼 순서가 뒤집히면 안 되는 비동기 호출(외부 API 호출, 이력 기록 등)이 사용자별로 있을 때 필요합니다.
비동기로 던지기만 하면 풀의 스레드가 여러 개라서 나중에 낸 작업이 먼저 끝날 수 있습니다.

### 동작 원리
1. 키마다 "마지막으로 제출된 작업의 Future"(꼬리, tail)를 맵에 보관합니다.
2. 새 작업은 그 꼬리가 끝난 뒤에 실행되도록 `handleAsync`로 이어 붙입니다.
3. 이어 붙인 새 Future가 그 키의 새 꼬리가 됩니다. 꼬리를 읽고 바꾸는 동작은 `ConcurrentHashMap.compute` 안에서 원자적으로 합니다.
4. 앞 작업이 실패해도 뒤 작업은 실행돼야 하므로 `thenRun`이 아니라 성공/실패를 모두 받는 `handleAsync`를 씁니다.
5. 작업이 끝나면 꼬리가 그대로일 때만 맵에서 지워 메모리가 계속 늘지 않게 합니다.

```text
key A: [작업1] -> [작업2] -> [작업3]   (체인: 순서 보장)
key B: [작업1] -> [작업2]
              \__ 같은 풀(스레드 4개)을 공유하며 A와 B는 동시에 진행
```

### 구성 요소/용어 정리
| 용어 | 뜻 |
|---|---|
| tail(꼬리) | 키별로 마지막에 제출된 작업의 Future. 다음 작업이 기다릴 대상 |
| `handleAsync` | 앞 Future의 성공/실패와 상관없이 풀에서 다음 단계를 실행 |
| `compute` | 키 단위로 읽고-쓰기를 원자적으로 하는 `ConcurrentHashMap` 메서드 |

### 코드로 보기
```java
public CompletableFuture<Void> submit(String key, Runnable task) {
    CompletableFuture<Void> next = tails.compute(key, (k, tail) -> {
        CompletableFuture<Void> prev =
                tail == null ? CompletableFuture.completedFuture(null) : tail;
        // handleAsync: prev가 실패해도 task는 실행된다
        return prev.handleAsync((r, e) -> { task.run(); return null; }, pool);
    });
    // 꼬리가 그대로일 때만 제거해야 뒤에 이어 붙은 작업의 체인이 끊기지 않는다
    next.whenComplete((r, e) -> tails.remove(key, next));
    return next;
}
```

### 비교
| 방식 | 같은 키 순서 | 느린 키의 영향 | 비고 |
|---|---|---|---|
| 풀에 그냥 submit | 보장 안 됨 | 없음 | 순서가 뒤집힐 수 있음 |
| 키 해시로 단일 스레드 N개에 고정 | 보장 | 같은 스레드의 다른 키도 대기 | 구현은 단순 |
| 키별 락(`synchronized`) | 락 획득 순서라 보장 약함 | 스레드가 락에서 놀며 풀 고갈 | 제출 순서 보장 아님 |
| Future 체인(이 노트) | 보장 | 그 키만 대기 | 꼬리 정리 필요 |

### 자주 하는 실수와 주의점
- `thenRun`/`thenRunAsync`로 잇기: 앞 작업이 예외로 끝나면 뒤 작업이 통째로 건너뛰어집니다.
- 꼬리를 `put`으로 덮어쓰기: 읽고 쓰는 사이에 다른 스레드가 끼어들어 체인이 갈라집니다. `compute`를 쓰세요.
- 정리할 때 `remove(key)`만 호출하기: 새 작업이 이미 이어졌는데 꼬리를 지워 순서가 깨집니다. `remove(key, value)`로 같은 값일 때만 지웁니다.
- 작업 안에서 블로킹(`join`)하면 풀 스레드가 묶입니다. 외부 호출에는 타임아웃을 두세요.

### 세션에서 나온 질문 정리
**Q. 상담사마다 스레드를 고정하면 안 되나요?**
A. 외부 서버가 느려지면 같은 스레드에 배정된 다른 사람도 같이 기다립니다. 체인은 느린 키만 기다립니다.

**Q. 등록과 삭제의 순서가 뒤집히면 무슨 일이 생기나요?**
A. 삭제가 먼저 처리되고 뒤늦게 등록이 끝나, 이미 끊긴 사용자의 정보가 외부 시스템에 남습니다.

**Q. 외부 서버가 전부 응답하지 않으면요?**
A. 풀의 스레드가 모두 묶여 어느 방식이든 밀립니다. 타임아웃과 풀 크기로 대응합니다.

## 🔎 더 공부할 것

- CompletableFuture.handle vs whenComplete - 예외를 이어받는 방식이 다르다
- ConcurrentHashMap.compute - 키 단위 원자적 갱신
- Actor 모델 / 메일박스 - 키별 직렬 처리의 일반화된 형태
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html - 공식 문서

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#CompletableFuture` `#concurrency` `#ordering` `#executor` | 2026-12-02 | [예제 보기](../../example/java/key-serial-async-chain) |
