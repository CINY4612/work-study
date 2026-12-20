<!-- meta (read by scripts, hidden on GitHub)
category: typescript
tags: [game-loop, clamp, ui-effect]
date: 2026-12-19
example: example/node-express/clamp-stacked-effect-strength
status: auto
-->

# 겹치는 화면 흔들림에 전체 상한 두기

> [!NOTE]
> 여러 이벤트가 같은 효과를 요청하면 값을 더하지 말고 가장 큰 값만 쓰고, 마지막에 전체 상한으로 자른다.

> [!WARNING]
> **헷갈린 점** · 개별 수치만 줄이면 연타나 동시 타격처럼 겹치는 순간에는 여전히 크게 흔들릴 수 있다.

## 📖 자세히

### 왜 겹칠 때 심해질까
한 번의 흔들림은 작아도, 3연타나 동시 타격은 짧은 시간에 요청을 여러 번 보낸다. 요청을 더하면 세기가 커지고, 매번 새로 시작하면 흔들림이 끊기지 않고 길어진다.

- 합치는 규칙: `현재 세기`와 `새 요청` 중 큰 값을 쓴다.
- 전체 상한: 어떤 요청이 와도 마지막에 `Math.min`으로 자른다(clamp).
- 빈도 줄이기: 연타는 마지막 타격만 요청하게 하면 체감이 더 줄어든다.

```ts
request(strength: number) {
  // 더하기(current + strength)가 아니라 큰 값을 고르고, 상한으로 자른다
  this.current = Math.min(this.cap, Math.max(this.current, strength));
}
```

상한을 호출하는 쪽마다 두면 새 효과를 추가할 때 빠뜨리기 쉽다. 값이 모이는 한 곳에 둔다.

## 🔎 더 공부할 것

- 감쇠(decay) - 프레임 시간에 비례해 줄여야 프레임 속도와 무관해진다
- https://developer.mozilla.org/en-US/docs/Web/API/Window/requestAnimationFrame - 프레임 단위 갱신
- prefers-reduced-motion - 움직임에 민감한 사용자를 위한 설정

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `typescript` | `#game-loop` `#clamp` `#ui-effect` | 2026-12-19 | [예제 보기](../../example/node-express/clamp-stacked-effect-strength) |
