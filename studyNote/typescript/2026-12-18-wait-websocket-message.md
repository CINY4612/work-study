<!-- meta (read by scripts, hidden on GitHub)
category: typescript
tags: [websocket, e2e, race-condition, promise]
date: 2026-12-18
example: example/node-express/wait-websocket-message
status: auto
-->

# 먼저 도착한 메시지도 놓치지 않는 대기

> [!NOTE]
> 웹소켓 메시지를 기다릴 때는 수신을 처음부터 기록하고, 이미 온 것을 먼저 확인한 뒤 새 메시지를 기다린다.

> [!WARNING]
> **헷갈린 점** · 대기를 건 뒤에 온 것만 보면 빠른 응답을 놓친다. 타임아웃 에러에는 그동안 받은 메시지 목록을 담는다.

## 📖 자세히

### 왜 이렇게 동작할까
이벤트 리스너는 **등록한 뒤에 발생한 이벤트만** 받는다. 버튼 클릭 후에 리스너를 걸면, 그 사이에 응답이 도착한 경우 영원히 기다리게 된다.

```ts
const found = this.history.find((m) => m.type === type);
if (found) return Promise.resolve(found); // 이미 온 메시지
// 없으면 리스너와 타이머를 걸고 기다린다
```

성공하든 타임아웃이든 리스너와 타이머는 정리한다. 남겨 두면 대기할 때마다 리스너가 쌓인다.

## 🔎 더 공부할 것

- events.once - 한 번만 받는 리스너도 등록 전 이벤트는 못 받는다
- https://nodejs.org/api/events.html - EventEmitter 공식 문서
- 실패 로그의 민감정보 가리기 - 토큰과 계정은 남기지 않는다

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `typescript` | `#websocket` `#e2e` `#race-condition` `#promise` | 2026-12-18 | [예제 보기](../../example/node-express/wait-websocket-message) |
