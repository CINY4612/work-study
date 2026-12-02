<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [session, websocket, ownership, multi-tab]
date: 2026-12-02
example: example/java/delete-when-last-session-closes
status: auto
-->

# 마지막 세션이 닫힐 때만 배정 삭제

> [!NOTE]
> 한 사용자가 탭을 여러 개 열 수 있으면, 세션 하나가 닫힐 때마다 지우지 말고 같은 사용자의 세션이 하나도 안 남았을 때만 지운다.

> [!WARNING]
> **헷갈린 점** · 세션 → 사용자로 저장하면 닫힌 세션만 알아도 사용자를 찾을 수 있다.

## 📖 자세히

### 왜 이렇게 동작할까
사용자 → 세션 1개로 저장하면 탭 A, B를 열고 B만 닫을 때 A가 살아있는데 외부에 등록된 정보가 지워집니다.
반대로 **세션 → 사용자** 맵으로 저장하면 (1) 닫힌 세션 ID만으로 사용자를 찾을 수 있고 (2) 같은 사용자의 다른 세션이 남았는지 값을 훑어 확인할 수 있습니다.
등록된 적 없는 세션(예: 고객 세션)은 맵에 없으니 아무것도 하지 않습니다.

```java
public synchronized Optional<String> close(String sessionId) {
    String agent = sessionToAgent.remove(sessionId);
    if (agent == null) return Optional.empty();          // 등록된 적 없는 세션
    boolean remains = sessionToAgent.containsValue(agent); // 같은 사용자의 다른 탭?
    return remains ? Optional.empty() : Optional.of(agent); // 마지막일 때만 삭제 대상
}
```

등록/삭제 호출이 서로 다른 스레드에서 올 수 있으므로 맵 변경은 `synchronized`로 묶고, 외부 호출 자체는 키별 직렬 처리로 순서를 맞춥니다.

## 🔎 더 공부할 것

- 키별 직렬 비동기 처리 - 등록/삭제 호출의 순서 보장
- 참조 카운트 - 개수를 세는 방식과의 비교
- WebSocket 연결 종료 이벤트 - 정상/비정상 종료 때 호출 보장

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#session` `#websocket` `#ownership` `#multi-tab` | 2026-12-02 | [예제 보기](../../example/java/delete-when-last-session-closes) |
