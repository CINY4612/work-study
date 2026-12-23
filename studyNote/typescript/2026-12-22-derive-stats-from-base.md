<!-- meta (read by scripts, hidden on GitHub)
category: typescript
tags: [derived-state, immutability, design]
date: 2026-12-22
example: example/node-express/derive-stats-from-base
status: auto
-->

# 효과를 기본값에서 다시 계산하기

> [!NOTE]
> 등급이 바뀔 때 현재 값에 효과를 덧곱하지 말고, 원래 기본값에 지금 등급의 효과만 적용해 새로 계산한다.

> [!WARNING]
> **헷갈린 점** · 덧곱하면 이전 효과가 남아 값이 끝없이 커지거나 줄고, 바꾼 순서에 따라 결과가 달라진다.

## 📖 자세히

### 왜 이렇게 동작할까
**파생 값**은 다른 값에서 계산해 낼 수 있는 값이다. 이를 저장해 두고 계속 고치면 과거의 변경이 모두 쌓인다. 기본값은 그대로 두고 '현재 선택'만 저장하면 언제 계산해도 결과가 같다.

```ts
// 잘못된 예: 등급을 올릴 때마다 이전 혜택 위에 또 곱한다
stats.pointRate = stats.pointRate * (100 + tier.pointBonus) / 100;

// 올바른 예: 항상 base에서 시작한다. base는 바꾸지 않는다
const statsFor = (base: Stats, tier: Tier): Stats => ({
  points: Math.round(base.points * (100 + tier.pointBonus) / 100),
  shippingFee: Math.round(base.shippingFee * (100 - tier.shippingDiscount) / 100),
});
```

효과를 '쌓는' 규칙이 필요하다면 적용 중인 효과 목록을 저장하고 `reduce`로 기본값부터 다시 계산한다. 쌓을지 바꿔 끼울지가 목록 관리만의 문제가 된다.

## 🔎 더 공부할 것

- Readonly<T> - 기본값 객체를 실수로 수정하지 않게 타입으로 막는다
- Event sourcing - 변경 기록에서 현재 상태를 계산하는 설계
- https://www.typescriptlang.org/docs/handbook/utility-types.html - 유틸리티 타입 공식 문서

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `typescript` | `#derived-state` `#immutability` `#design` | 2026-12-22 | [예제 보기](../../example/node-express/derive-stats-from-base) |
