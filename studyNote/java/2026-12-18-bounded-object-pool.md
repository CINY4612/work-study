<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [object-pool, gc, resource-limit, game-loop]
date: 2026-12-18
example: example/java/bounded-object-pool
status: auto
-->

# 객체 풀링과 동시 개수 상한 개념 정리

> [!NOTE]
> 객체 풀은 객체를 미리 만들어 빌려주고 돌려받는 구조다. 생성과 GC(메모리 자동 회수) 부담을 줄이고 동시 개수의 상한도 정한다.

> [!WARNING]
> **헷갈린 점** · 반납할 때 상태 초기화와 중복 반납 방지가 필요하다. 여러 개가 한 묶음이면 전부 확보할 수 있을 때만 빌려준다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
**객체 풀(object pool)** 은 자주 생기고 금방 사라지는 객체를 미리 만들어 두고 재사용하는 구조다. 게임의 총알처럼 1초에 수십 개가 생겼다 사라지면 생성 비용과 GC가 반복되고, GC가 도는 순간 화면이 끊길 수 있다. 풀 크기는 곧 **동시에 존재할 수 있는 개수의 상한**이 되어 최악의 부하도 예측할 수 있다.

### 동작 원리
1. 시작할 때 정해진 개수를 만들어 `free` 목록에 넣는다.
2. 필요하면 `free`에서 꺼내 값을 채우고 활성 상태로 바꾼다.
3. 수명이 끝나면 상태를 지우고 `free`에 되돌린다.
4. 비어 있으면 새로 만들지 않고 거절한다. 거절했을 때의 행동은 호출자가 정한다.

```text
[free 목록] --acquire--> [사용 중]
     ^                      |
     +---- reset, release --+
```

### 구성 요소/용어 정리
| 용어 | 뜻 |
|---|---|
| capacity | 풀이 가진 객체 총수 |
| acquire / release | 빌리기 / 돌려주기 |
| 쿼터(quota) | 한 종류가 쓸 수 있는 최대 몫 |
| all-or-nothing | 요청한 개수를 전부 줄 수 없으면 하나도 주지 않음 |

### 코드로 보기
```java
Optional<List<Bullet>> tryAcquire(Owner owner, int count) {
    // 하나라도 모자라면 아무것도 꺼내지 않는다 (반쪽짜리 탄막 방지)
    if (count > free.size()) return Optional.empty();
    // 적 탄은 따로 상한을 둬서 플레이어 몫을 남긴다
    if (owner == Owner.ENEMY && enemyActive + count > enemyLimit) return Optional.empty();
    ...
}
```
```java
void release(Bullet bullet) {
    if (!bullet.active) return;          // 두 번 반납하면 같은 객체가 두 곳에 빌려진다
    if (bullet.owner == Owner.ENEMY) enemyActive--;
    bullet.reset();                      // 이전 값이 다음 사용자에게 새지 않게 한다
    free.push(bullet);
}
```

### 비교
| 구분 | 매번 new | 객체 풀 | 커넥션/스레드 풀 |
|---|---|---|---|
| 목적 | 단순함 | 할당 감소, 상한 | 비싼 자원 재사용, 상한 |
| 비었을 때 | 해당 없음 | 거절 | 보통 대기 후 타임아웃 |
| 주의점 | GC 부담 | 초기화 누락 | 반납 누락(누수) |

일반 자바 객체는 생성이 싸서 무작정 풀을 만들면 오히려 코드만 복잡해진다. 측정해서 문제가 되거나 상한이 필요할 때 쓴다.

### 자주 하는 실수와 주의점
- 반납할 때 일부 필드를 초기화하지 않아 이전 상태가 남는다.
- 반납한 객체의 참조를 계속 들고 있다가 값을 바꾼다.
- 상한 하나를 모두가 같이 써서 한쪽이 전부 차지한다.
- 경고 표시를 먼저 띄운 뒤 객체 확보에 실패한다. 확보 가능 여부를 먼저 확인한다.
- 위 코드는 단일 스레드(게임 루프)용이다. 여러 스레드가 쓰면 동기화가 필요하다.

### 세션에서 나온 질문 정리
**Q. 상대 총알도 전체 상한에 넣을까?**  
A. 넣되 상대 몫을 따로 제한한다. 화면 전체 부하는 묶으면서 내 공격이 막히지 않는다.

**Q. 탄이 모자라면 남은 만큼만 쏠까?**  
A. 그 패턴을 통째로 건너뛴다. 일부만 나가면 의도한 모양이 깨진다.

## 🔎 더 공부할 것

- GC의 young generation - 짧게 사는 객체가 싸게 회수되는 이유
- Semaphore - 객체 없이 동시 개수만 제한하는 방법
- 커넥션 풀 타임아웃 - 비었을 때 대기와 거절의 차이

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#object-pool` `#gc` `#resource-limit` `#game-loop` | 2026-12-18 | [예제 보기](../../example/java/bounded-object-pool) |
