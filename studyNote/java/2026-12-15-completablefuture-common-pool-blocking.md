<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [completablefuture, forkjoinpool, thread-pool]
date: 2026-12-15
example: example/java/completablefuture-common-pool-blocking
status: auto
-->

# supplyAsync 기본 풀과 블로킹 호출

> [!NOTE]
> executor 없는 supplyAsync는 JVM이 함께 쓰는 commonPool에서 돌아, 블로킹 호출이 많으면 뒤 작업이 대기한다.

> [!WARNING]
> **헷갈린 점** · 기본 병렬도는 보통 코어 수-1이다. 병렬도가 2 미만이면 순차 실행이 아니라 작업마다 새 스레드를 만든다.

## 📖 자세히

### 왜 이렇게 동작할까
`ForkJoinPool.commonPool()`은 CPU 계산용으로 크기를 잡은 공용 풀이고, 병렬 스트림도 같이 쓴다. HTTP 호출처럼 응답을 기다리는 **블로킹 작업**은 CPU를 안 써도 스레드를 붙잡는다.

- 코어 3개: 병렬도 2 -> 호출 4개 중 2개씩 처리된다.
- 코어 1~2개: 병렬도 1 -> `CompletableFuture`는 commonPool 대신 작업마다 새 스레드를 만든다(Java 21 기준).

작은 내부 도구라면 기본 풀로도 충분하지만, 호출 대상이 늘거나 느려질 수 있으면 전용 executor를 넘긴다.

```java
// 블로킹 호출 전용 풀: 다른 코드의 계산 작업과 섞이지 않는다
var executor = Executors.newVirtualThreadPerTaskExecutor(); // Java 21 가상 스레드
var future = CompletableFuture
        .supplyAsync(() -> client.fetchCount(node), executor)
        .completeOnTimeout(0, 1, TimeUnit.SECONDS); // 대기 시간까지 포함해서 잰다
```
주의: `completeOnTimeout`의 시간은 풀에서 차례를 기다리는 동안에도 흐른다. 풀이 막히면 **호출해 보지도 않은 작업**이 기본값으로 끝날 수 있다. 또 원래 작업을 취소하지는 않으므로 HTTP 클라이언트의 타임아웃도 따로 설정한다.

## 🔎 더 공부할 것

- 가상 스레드 - 블로킹 작업이 많을 때 풀 크기 고민을 줄여준다
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/CompletableFuture.html - 기본 executor 규칙
- orTimeout과 completeOnTimeout의 차이 - 예외로 끝낼지 기본값으로 끝낼지

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#completablefuture` `#forkjoinpool` `#thread-pool` | 2026-12-15 | [예제 보기](../../example/java/completablefuture-common-pool-blocking) |
