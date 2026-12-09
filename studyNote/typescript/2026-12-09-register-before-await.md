<!-- meta (read by scripts, hidden on GitHub)
category: typescript
tags: [async, await, race-condition, event]
date: 2026-12-09
example: example/node-express/register-before-await
status: auto
-->

# await 전에 등록해야 하는 매핑과 이벤트 경쟁

> [!NOTE]
> async 핸들러에서 await 뒤에 매핑을 등록하면, 그 사이에 도착한 이벤트는 매핑을 보지 못합니다. 그래서 '될 때도 있고 안 될 때도 있는' 버그가 생깁니다.

> [!WARNING]
> **헷갈린 점** · 다른 이벤트가 참조할 상태는 await 앞에서 동기로 먼저 등록하고, 느린 조회는 그 뒤에 합니다.

## 📖 자세히

### 왜 타이밍에 따라 달라지나
`await`를 만나면 함수가 거기서 멈추고 이벤트 루프로 제어를 돌려줍니다. 그 사이 다른 메시지 핸들러(예: 미디어 도착)가 먼저 실행될 수 있습니다. 매핑 등록이 await 뒤에 있으면 그 핸들러는 빈 매핑을 봅니다. 그래서 영상이 엉뚱한 타일에 그려지거나, 멤버 정보가 없어 에러가 납니다.

```ts
async onJoin(p: Member) {
  this.links.set(p.id, p.linkedTo); // 먼저 동기로 등록
  await this.loadMemberInfo(p);    // 느린 작업은 뒤에
}
onMedia(id: string) {
  const tile = this.links.get(id) ?? id; // 매핑이 있으면 짝 타일에 합친다
}
```
멤버 정보가 아직 없을 수 있는 핸들러는 `?.`와 기본값으로 방어합니다.

## 🔎 더 공부할 것

- 마이크로태스크와 await 재개 순서 - 어떤 코드가 끼어들 수 있는지
- https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Operators/await - await 동작

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `typescript` | `#async` `#await` `#race-condition` `#event` | 2026-12-09 | [예제 보기](../../example/node-express/register-before-await) |
