<!-- meta (read by scripts, hidden on GitHub)
category: javascript
tags: [idempotent, finally, cleanup, event-handling]
date: 2026-12-09
example: example/node-express/end-room-once-on-any-leave
status: auto
-->

# 여럿 중 한 명만 나가도 방을 한 번만 종료하기

> [!NOTE]
> 핵심 참여자 중 누가 나가도 종료를 실행하되, 정리 중 예외가 나도 finally로 종료를 보장하고 플래그로 한 번만 실행한다.

> [!WARNING]
> **헷갈린 점** · 정리 코드가 먼저 던지면 종료가 건너뛰어지는 것이 흔한 원인이다. 종료는 반드시 finally에 둔다.

## 📖 자세히

### 왜 이렇게 동작할까
퇴장 이벤트는 여러 경로(전화 끊김, 영상 이탈, 종료 버튼)에서 겹쳐 올 수 있다. 그래서 종료 함수는 ① 어떤 경로로 호출돼도 실행되고 ② 여러 번 불려도 한 번만 실행되어야 한다(멱등). 또 화면 정리(cleanup) 중 예외가 나면 그 아래 줄이 실행되지 않으므로, 종료 호출은 `finally`에 둔다. `finally`는 예외가 나도 실행되고, 예외 자체는 그대로 밖으로 전달된다.

```ts
leave(id: string): void {
  if (!this.critical.has(id)) return;   // 핵심 참여자가 아니면 무시
  try {
    this.cleanup();                      // 여기서 던질 수 있다
  } finally {
    this.end();                          // 던져도 종료는 반드시 실행
  }
}

end(): void {
  if (this.ended) return;                // 두 번째 호출부터는 무시
  this.ended = true;
  this.onEnd();
}
```

## 🔎 더 공부할 것

- try/finally와 return - finally가 return보다 나중에 실행되는 순서
- 멱등성(idempotency) - 재시도와 중복 이벤트에 안전한 함수 설계
- Promise.finally - 비동기 코드의 같은 패턴

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `javascript` | `#idempotent` `#finally` `#cleanup` `#event-handling` | 2026-12-09 | [예제 보기](../../example/node-express/end-room-once-on-any-leave) |
