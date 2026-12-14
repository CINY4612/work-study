<!-- meta (read by scripts, hidden on GitHub)
category: typescript
tags: [flaky-test, threshold, performance]
date: 2026-12-14
example: example/node-express/flaky-threshold-margin
status: auto
-->

# 기준값이 정상값과 같으면 테스트가 흔들린다

> [!NOTE]
> 측정값은 정상이어도 조금씩 흔들린다. 15fps 영상에 'fps 15 이상'을 걸면 14.6이 나와 실패할 수 있다.

> [!WARNING]
> **헷갈린 점** · 합격선은 목표값이 아니라 '여기 아래면 진짜 문제'인 값에 둔다.

## 📖 자세히

### 왜 흔들릴까
fps(초당 프레임 수)처럼 시간 동안 센 값은 측정 시작 시점, CPU 부하, 창 표시 여부에 따라 조금씩 달라진다. 합격선이 원본 값과 같으면 정상 결과의 일부가 항상 선 아래로 떨어진다. 이렇게 코드 변화 없이 성공과 실패를 오가는 테스트를 flaky 테스트라고 한다.

```ts
const samples = [15.6, 14.6, 15.1]; // 모두 정상 동작
samples.every((fps) => fps >= 15); // false: 가끔 실패
samples.every((fps) => fps >= 12); // true: 진짜 저하만 잡는다
```

기준을 낮추는 대신 입력을 30fps로 올려 여유를 만들 수도 있지만, 파일 크기와 실행 비용이 늘어난다.

## 🔎 더 공부할 것

- flaky test - 원인 분류(타이밍, 순서 의존, 공유 상태)
- 중앙값과 백분위수 - 튀는 측정값에 덜 흔들리는 판정 기준

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `typescript` | `#flaky-test` `#threshold` `#performance` | 2026-12-14 | [예제 보기](../../example/node-express/flaky-threshold-margin) |
