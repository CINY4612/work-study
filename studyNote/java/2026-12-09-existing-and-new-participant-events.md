<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [event, room, race, media]
date: 2026-12-09
example: example/java/existing-and-new-participant-events
status: auto
-->

# 입장 이벤트만 보면 먼저 있던 참가자를 놓친다

> [!NOTE]
> 방에 늦게 들어간 쪽은 '기존 참가자 목록'으로만 먼저 있던 사람을 알 수 있습니다. 그래서 새 입장 이벤트와 같은 처리를 양쪽에서 해야 합니다.

> [!WARNING]
> **헷갈린 점** · 영상만 있는 참가자가 들어오면 음성 연결을 덮어쓰지 않도록 조건을 걸어야 합니다.

## 📖 자세히

### 왜 놓치나
방(채팅방, 통화방) 서버는 보통 두 가지 이벤트를 보냅니다.
- 내가 들어갈 때 한 번: 이미 있던 참가자 목록(existing)
- 그 뒤 누가 들어올 때마다: 새 참가자(new)

'새 참가자' 이벤트에서만 연결하면, 상대가 먼저 들어와 있던 경우를 놓칩니다. 그래서 들어오는 순서에 따라 한쪽 방향만 소리가 안 들리는 버그가 생깁니다. 같은 이유로 회원 타입 같은 정보도 existing 경로에서는 비어 있을 수 있습니다.

```java
public void onExisting(List<Participant> ps) { ps.forEach(this::consider); } // 같은 처리를
public void onNew(Participant p) { consider(p); }                         // 두 경로에서
private void consider(Participant p) {
    if (!p.hasAudio()) return; // 영상만 있는 참가자는 음성 연결을 덮어쓰지 않음
    audioFrom = p.id();
}
```

## 🔎 더 공부할 것

- 이벤트 소싱의 스냅샷 + 증분 패턴 - 초기 상태와 변경 이벤트를 함께 쓰는 이유
- WebRTC 트랙 종류(audio/video) - 미디어별로 연결을 분리하는 이유

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#event` `#room` `#race` `#media` | 2026-12-09 | [예제 보기](../../example/java/existing-and-new-participant-events) |
