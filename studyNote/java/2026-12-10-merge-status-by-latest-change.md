<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [merge, last-write-wins, timestamp, redundancy]
date: 2026-12-10
example: example/java/merge-status-by-latest-change
status: auto
-->

# 서버별 상태는 가장 최근 변경값으로 합치기

> [!NOTE]
> 여러 서버에 같은 사용자의 상태가 남아 있으면, 값과 함께 저장한 변경 시각을 비교해 가장 최근 값을 쓴다.

> [!WARNING]
> **헷갈린 점** · 서버를 옮긴 사용자는 옛 서버에 이전 상태가 남을 수 있어서, '자기 서버 우선'으로 합치면 틀린 값이 보인다.

## 📖 자세히

### 왜 변경 시각이 필요할까
사용자가 서버 1에서 서버 2로 옮겨 가도, 서버 1 저장소에 남은 이전 상태가 바로 지워진다는 보장은 없다. 두 서버의 값을 단순히 합치면 같은 사용자가 두 번 나오거나, 먼저 읽은 쪽 값이 이긴다. 그래서 상태를 저장할 때 변경 시각을 함께 넣는다(예: Redis sorted set의 score). 합칠 때는 시각이 더 큰 값을 고른다. 이 방식을 last-write-wins(마지막에 쓴 값이 이긴다)라고 한다.

```java
Map<String, StatusEntry> merged = new HashMap<>();
for (Map<String, StatusEntry> node : perNode) {
    node.forEach((userId, entry) ->
        // 이미 있으면 변경 시각이 더 최근인 쪽을 남긴다
        merged.merge(userId, entry,
            (a, b) -> b.changedAtMillis() > a.changedAtMillis() ? b : a));
}
```

목록(진행 중인 방, 주문 ID 등)은 순서를 지키면서 중복만 제거하면 된다(`LinkedHashSet`). 연결할 수 없는 서버는 빈 결과로 보고 건너뛰면, 그 서버가 꺼져 있어도 나머지 서버 값으로 계속 동작한다.

## 🔎 더 공부할 것

- 시계 차이(clock skew)와 NTP - 서버 간 시각이 어긋나면 최근 값 판정이 틀린다
- Map.merge - 키 충돌 시 합치는 함수를 넘기는 표준 API
- 벡터 클럭 - 시각 대신 버전으로 순서를 정하는 방법

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#merge` `#last-write-wins` `#timestamp` `#redundancy` | 2026-12-10 | [예제 보기](../../example/java/merge-status-by-latest-change) |
