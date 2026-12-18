<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [time, duration, state, testing]
date: 2026-12-18
example: example/java/timestamp-based-recharge
status: auto
-->

# 타임스탬프로 계산하는 횟수 충전 개념 정리

> [!NOTE]
> 시간마다 1개씩 차는 횟수는 타이머를 돌리지 말고, 저장한 기준 시각과 현재 시각의 차이로 필요할 때 계산한다.

> [!WARNING]
> **헷갈린 점** · 기준 시각을 '지금'으로 덮으면 자투리 시간이 사라진다. 충전한 개수 × 간격만큼만 앞으로 옮긴다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
최대치가 있고 일정 시간마다 1개씩 다시 차는 값(이용권, 재시도 횟수 등)을 **저장된 시각으로 계산**하는 방식이다. 타이머는 프로그램이 꺼지면 멈춘다. 하지만 시각 두 개의 차이는 꺼져 있던 시간까지 포함한다.

### 동작 원리
1. `남은 개수`와 `충전 기준 시각`을 저장한다.
2. 값을 읽거나 쓰기 직전에 `지금 - 기준 시각`을 구한다.
3. 그 시간을 충전 간격으로 나눈 몫이 새로 찬 개수다.
4. 최대치를 넘으면 자르고 충전을 멈춘다(기준 시각 없음).
5. 덜 찼으면 기준 시각을 `충전한 개수 × 간격`만큼만 옮긴다.

```text
5개(가득) --사용--> 4개, 기준=10:00
10:45에 조회 -> 45분 / 30분 = 1개 -> 5개, 충전 중지

2개, 기준=10:00
10:45에 조회 -> 3개, 기준=10:30 (남은 15분은 유지)
```

### 구성 요소/용어 정리
| 용어 | 뜻 |
|---|---|
| 타임스탬프 | 어느 순간을 나타내는 저장 값. Java에서는 `Instant` |
| 충전 간격 | 1개가 차는 데 걸리는 시간 (`Duration`) |
| 지연 계산 | 미리 갱신하지 않고 필요할 때 계산하는 것 |
| Clock | 현재 시각을 주는 객체. 테스트에서 바꿔 끼울 수 있다 |

### 코드로 보기
```java
State refresh(State s, Instant now) {
    if (s.count() >= MAX) return s;               // 가득이면 충전하지 않는다
    Duration elapsed = Duration.between(s.from(), now);
    if (elapsed.isNegative()) return s;           // 시계가 뒤로 가면 0으로 본다
    long gained = elapsed.dividedBy(INTERVAL);    // 몫 = 새로 찬 개수
    if (s.count() + gained >= MAX) return new State(MAX, null);
    // now가 아니라 사용한 간격만큼만 옮겨야 자투리 시간이 남는다
    return new State(s.count() + (int) gained, s.from().plus(INTERVAL.multipliedBy(gained)));
}
```
```java
State use(State s, Instant now) {
    State cur = refresh(s, now);                  // 쓰기 전에 먼저 반영
    if (cur.count() == 0) throw new IllegalStateException("남은 횟수 없음");
    // 가득 찬 상태에서 처음 쓸 때만 카운트다운을 새로 시작한다
    Instant from = cur.count() == MAX ? now : cur.from();
    return new State(cur.count() - 1, from);
}
```

### 비교
| 방식 | 꺼져 있을 때 | 테스트 | 비용 |
|---|---|---|---|
| 타이머/스케줄러로 +1 | 멈춘다 | 시간을 기다려야 함 | 대상이 많으면 계속 돈다 |
| 타임스탬프로 계산 | 반영된다 | 시각을 인자로 넣으면 끝 | 조회할 때만 계산 |

### 자주 하는 실수와 주의점
- 조회할 때마다 기준 시각을 `now`로 바꾸면, 자주 확인할수록 영원히 안 찬다.
- 이미 덜 찬 상태에서 또 사용할 때 기준 시각을 새로 잡으면 진행 중이던 충전이 사라진다.
- 기기 시간은 사용자가 바꿀 수 있다. 앞으로 돌리면 공짜로 찬다. 악용을 막아야 하면 서버 시각을 기준으로 삼는다.

### 헷갈리기 쉬운 질문
- **Q. 앱이 꺼져 있어도 차야 하는데 백그라운드 작업이 필요한가?** A. 필요 없다. 다시 켰을 때 시각 차이로 계산한다.
- **Q. 시계가 뒤로 가면?** A. 지난 시간을 0으로 본다. 음수를 그대로 계산에 넣지 않는다.

## 🔎 더 공부할 것

- java.time.Clock - 현재 시각을 주입해 시간 의존 코드를 테스트한다
- 토큰 버킷 - 같은 계산을 요청 속도 제한에 쓴다
- 서버 시각 검증 - 클라이언트 시계를 믿을 수 없는 이유

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#time` `#duration` `#state` `#testing` | 2026-12-18 | [예제 보기](../../example/java/timestamp-based-recharge) |
