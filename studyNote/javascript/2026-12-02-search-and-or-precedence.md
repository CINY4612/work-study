<!-- meta (read by scripts, hidden on GitHub)
category: javascript
tags: [search, parsing, precedence]
date: 2026-12-02
example: example/node-express/search-and-or-precedence
status: auto
-->

# &&와 ||가 섞인 검색식의 계산 순서

> [!NOTE]
> 검색어를 ||로 먼저 쪼개 OR로 묶고, 각 조각을 &&로 쪼개 AND로 묶으면 괄호 없이도 AND가 OR보다 먼저 계산된다.

> [!WARNING]
> **헷갈린 점** · 괄호는 지원하지 않으니 "A && B || C"는 (A && B) || C 로 읽힌다.

## 📖 자세히

### 왜 이렇게 동작할까
프로그래밍 언어에서 `&&`가 `||`보다 우선순위가 높은 것과 같은 규칙을 문자열 분할로 구현한 것입니다.
1. `||`로 먼저 나눕니다. 각 조각은 "서로 OR 관계"입니다.
2. 각 조각을 `&&`로 나눕니다. 그 안의 용어는 "모두 포함"(AND)이어야 합니다.
3. 조각 중 하나라도 만족하면 통과(`some`), 조각 안의 용어는 전부 만족해야 통과(`every`)입니다.

```ts
export function matchQuery(query: string, haystack: string): boolean {
  const text = haystack.toLowerCase();
  const groups = query
    .split('||')
    .map((g) => g.split('&&').map((t) => t.trim().toLowerCase()).filter(Boolean))
    .filter((g) => g.length > 0);
  if (groups.length === 0) return true; // 빈 검색어는 전부 통과
  return groups.some((g) => g.every((t) => text.includes(t)));
}
```

빈 용어(`A &&`처럼 끝에 남은 것)는 걸러야 입력 중에도 결과가 갑자기 비지 않습니다. `||`가 우선순위가 낮다는 점을 모르면 "RM && 노드 || Cipher"가 "RM이면서 (노드 또는 Cipher)"인 줄 착각하기 쉽습니다.

## 🔎 더 공부할 것

- 재귀 하향 파서 - 괄호까지 지원하려면 문자열 분할로는 부족하다
- 연산자 우선순위와 단락 평가 - 언어의 &&, || 동작 원리
- https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Operators/Operator_precedence - 연산자 우선순위

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `javascript` | `#search` `#parsing` `#precedence` | 2026-12-02 | [예제 보기](../../example/node-express/search-and-or-precedence) |
