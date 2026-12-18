<!-- meta (read by scripts, hidden on GitHub)
category: typescript
tags: [pointer-events, long-press, state-machine, input]
date: 2026-12-18
example: example/node-express/tap-and-long-press
status: auto
-->

# 짧게 누르기와 길게 누르기 판정 개념 정리

> [!NOTE]
> 누르는 순간에는 짧은지 긴지 알 수 없다. 그래서 짧은 동작은 뗄 때, 긴 동작은 기준 시간이 지난 순간에 실행한다.

> [!WARNING]
> **헷갈린 점** · 한 번의 누름은 한 번만 실행돼야 한다. 긴 동작 뒤의 release와 취소를 상태로 구분한다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
한 버튼에 **누른 시간**으로 두 동작을 나누는 입력 방식이다. 모바일처럼 버튼 자리가 부족할 때 쓴다. 단순히 `click` 하나로는 누른 시간을 알 수 없어 누름과 뗌을 따로 받아야 한다.

### 동작 원리
1. 누르면 시작 시각을 기록하고 아직 아무것도 실행하지 않는다.
2. 누른 채 기준 시간(예: 500ms)이 지나면 긴 동작을 바로 실행하고 `실행함`으로 표시한다.
3. 그 전에 떼면 짧은 동작을 실행한다.
4. 중간에 취소되면 아무것도 실행하지 않는다.

```text
idle --press--> holding --500ms--> 긴 동작 --> idle
                  |--release--> 짧은 동작 --> idle
                  |--cancel---> (없음)    --> idle
```

### 구성 요소/용어 정리
| 용어 | 뜻 |
|---|---|
| pointerdown / pointerup | 마우스·터치·펜을 함께 다루는 누름/뗌 이벤트 |
| pointercancel | 스크롤 시작 등으로 브라우저가 입력을 가져갈 때 |
| 홀드 게이지 | 긴 동작까지 남은 시간을 보여주는 표시 |
| pointer capture | 손가락이 밖으로 나가도 처음 요소가 이벤트를 계속 받는 것 |

### 코드로 보기
```ts
press(now: number): number {
  if (this.charges === 1) return this.use(1); // 선택지가 하나면 기다릴 이유가 없다
  if (this.charges > 1) this.startedAt = now; // 판정 시작
  return 0;
}

tick(now: number): number {
  if (this.startedAt === null || now - this.startedAt < HOLD_MS) return 0;
  return this.use(this.charges); // use()가 startedAt을 지워 중복 실행을 막는다
}
```
```ts
// 시간 판단은 클래스에 두고, DOM은 이벤트 전달만 한다
button.addEventListener('pointerdown', () => hold.press(performance.now()));
button.addEventListener('pointerup', () => hold.release());
button.addEventListener('pointercancel', () => hold.cancel());
```

### 비교
| 방식 | 실행 시점 | 특징 |
|---|---|---|
| 누르자마자 실행 | pointerdown | 가장 빠르지만 길이를 구분할 수 없다 |
| 짧게/길게 | 뗄 때 또는 기준 시간 | 짧은 동작이 약간 늦게 느껴진다 |
| 더블 탭 | 두 번째 탭 | 첫 탭을 잠시 보류해야 한다 |

### 자주 하는 실수와 주의점
- 긴 동작 뒤 `pointerup`에서 짧은 동작까지 실행한다.
- `pointercancel`을 처리하지 않아 누른 상태가 남는다.
- 터치는 암묵적 pointer capture 때문에 손가락을 밖으로 빼도 `pointerleave`가 바로 오지 않는다. 좌표를 확인하거나 capture를 해제해야 한다.
- 시간을 코드 안에서 직접 읽으면 테스트가 실제로 기다려야 한다. 시각을 인자로 받는다.

### 세션에서 나온 질문 정리
**Q. 짧은 동작은 왜 누를 때 실행하지 않을까?**  
A. 그 순간에는 길게 누를지 알 수 없다.

**Q. 긴 동작은 손을 떼야 실행될까?**  
A. 기준 시간이 차는 순간 실행하면 떼는 동작을 기다리지 않아도 되고, 게이지가 찬 것과 결과가 일치한다.

## 🔎 더 공부할 것

- https://developer.mozilla.org/en-US/docs/Web/API/Pointer_events - 공식 문서
- CSS touch-action - 길게 누르는 중 스크롤이 입력을 가져가지 않게 하기
- requestAnimationFrame - 홀드 게이지를 그리는 방법

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `typescript` | `#pointer-events` `#long-press` `#state-machine` `#input` | 2026-12-18 | [예제 보기](../../example/node-express/tap-and-long-press) |
