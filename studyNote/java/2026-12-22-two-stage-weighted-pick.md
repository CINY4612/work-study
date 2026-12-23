<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [random, weighted-sampling, design]
date: 2026-12-22
example: example/java/two-stage-weighted-pick
status: auto
-->

# 2단계 가중치 랜덤 개념 정리

> [!NOTE]
> 묶음을 먼저 뽑고 그 안에서 항목을 뽑으면, 항목 수가 많은 묶음이 저절로 더 자주 나오는 일이 없다.

> [!WARNING]
> **헷갈린 점** · 가중치는 확률(%)이 아니라 비율이라 실제 확률은 '내 가중치 / 전체 가중치 합'이다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
**가중치 랜덤**은 후보마다 무게를 주고 무게에 비례해 뽑는 방식이다. 모든 항목을 한 통에 넣고 뽑으면 책이 많은 장르가 그만큼 자주 추천된다. 장르끼리의 비율을 따로 정하려면 '장르 → 책' 두 단계로 나눠 뽑는다.

### 동작 원리
1. 장르마다 가중치를 정한다. 좋아한 책이 있는 장르는 ×1.5를 곱한다.
2. 전체 합에 대한 비율로 장르 하나를 고른다.
3. 고른 장르 안에서 책 가중치로 책 하나를 고른다.
4. 한 책의 최종 확률은 `장르 확률 × 장르 안 확률`이다.

```text
[전체] --장르 가중치--> [장르] --책 가중치--> [책]
```

### 구성 요소/용어 정리
| 용어 | 뜻 |
| --- | --- |
| 가중치 | 다른 후보와 비교한 상대적인 무게 |
| 누적 합 | 무게를 차례로 더한 값. 난수가 어느 구간에 떨어졌는지 볼 때 쓴다 |
| 시드 | 난수 순서를 고정하는 시작값. 테스트를 재현할 수 있다 |

### 코드로 보기
```java
// r은 0 이상 1 미만의 난수
static <K> K pick(Map<K, Double> weights, double r) {
    double total = weights.values().stream().mapToDouble(Double::doubleValue).sum();
    double target = r * total;      // 0 ~ 전체 합 사이의 한 점
    double cumulative = 0;
    K last = null;
    for (var e : weights.entrySet()) {
        cumulative += e.getValue(); // 구간의 오른쪽 끝
        last = e.getKey();
        if (target < cumulative) return last;
    }
    return last;                    // 부동소수점 오차 대비
}
```

### 비교
| 방식 | 장르 비율 | 책을 추가하면 |
| --- | --- | --- |
| 한 통에서 뽑기 | 책 수에 따라 달라짐 | 다른 장르 확률까지 바뀜 |
| 2단계 뽑기 | 장르 가중치로 정함 | 그 장르 안의 확률만 바뀜 |

### 자주 하는 실수와 주의점
- 가중치 1.5를 '확률 +50%p'로 읽는 실수. 전체 합도 같이 커지므로 확률은 1.5배보다 덜 오른다.
- 순서가 정해지지 않는 `Map.of`를 쓰면 같은 시드여도 결과가 달라질 수 있다. `LinkedHashMap`을 쓴다.
- 후보가 없는 묶음은 뽑기 전에 빼야 한다.

### 세션에서 나온 질문 정리
- Q. 후보가 5개인 묶음은 더 자주 나오는가? A. 아니다. 묶음을 먼저 뽑으므로 후보 수는 묶음 확률에 영향이 없다.
- Q. 공용 1.0, 장르 5개가 각 0.8이면? A. 합이 5.0이라 공용 20%, 장르마다 16%다.
- Q. 한 장르에 ×1.5를 주면? A. 합이 5.4가 되어 그 장르 약 22%, 공용 약 18.5%, 나머지 약 14.8%다.
- Q. 그 장르 책 5권 중 좋아한 책(가중치 2)이 나올 확률은? A. 2 / 6, 약 33%다.

## 🔎 더 공부할 것

- 누적 합 + 이진 탐색 - 후보가 많을 때 선택을 빠르게 한다
- Alias method - 가중치 랜덤을 O(1)에 뽑는 알고리즘
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Random.html - 시드와 재현성

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#random` `#weighted-sampling` `#design` | 2026-12-22 | [예제 보기](../../example/java/two-stage-weighted-pick) |
