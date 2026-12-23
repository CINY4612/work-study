<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [time, nanotime, testing]
date: 2026-12-22
example: example/java/pausable-elapsed-time
status: auto
-->

# 일시정지를 뺀 경과 시간 재기

> [!NOTE]
> '끝 시각 - 시작 시각'에는 멈춰 있던 시간도 들어가므로, 실행 중인 구간만 따로 더해야 한다.

> [!WARNING]
> **헷갈린 점** · 경과 시간은 시계 보정에 흔들리는 currentTimeMillis 대신 System.nanoTime으로 잰다.

## 📖 자세히

### 왜 이렇게 동작할까
타이머는 '지금까지 쌓인 시간'과 '현재 구간이 시작한 시각'만 가지면 된다. 멈출 때 현재 구간을 누적값에 더하고, 다시 시작할 때 구간 시작 시각을 새로 잡는다.

멈추는 이유가 여러 개면(메뉴, 안내창 등) 참/거짓 하나로는 부족하다. 두 창이 겹쳤다가 하나만 닫혀도 타이머가 다시 돌기 때문이다. 이유를 `Set`에 담고 비었을 때만 다시 잰다.

```java
void pause(String reason) {
    if (reasons.isEmpty()) accumulated += clock.getAsLong() - startedAt; // 첫 정지에만 누적
    reasons.add(reason);
}

void resume(String reason) {
    if (reasons.remove(reason) && reasons.isEmpty()) {
        startedAt = clock.getAsLong(); // 모두 풀렸을 때 새 구간 시작
    }
}
```

시계를 `LongSupplier`(long 값을 돌려주는 함수형 인터페이스)로 주입하면 테스트에서 `sleep` 없이 시간을 원하는 만큼 흘릴 수 있다.

## 🔎 더 공부할 것

- System.nanoTime vs currentTimeMillis - 단조 시계와 벽시계의 차이
- java.time.Clock 주입 - 현재 시각에 의존하는 코드 테스트
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/System.html - nanoTime 공식 설명

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#time` `#nanotime` `#testing` | 2026-12-22 | [예제 보기](../../example/java/pausable-elapsed-time) |
