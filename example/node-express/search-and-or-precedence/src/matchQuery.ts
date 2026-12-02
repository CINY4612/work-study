/** `A && B || C` 형태의 검색식. && 가 || 보다 먼저 계산되고 괄호는 지원하지 않는다. */
export function matchQuery(query: string, haystack: string): boolean {
  const text = haystack.toLowerCase();
  const groups = query
    .split('||') // 1) OR로 먼저 나눈다 (우선순위가 낮은 연산자부터)
    .map((g) =>
      g
        .split('&&') // 2) 각 조각 안에서 AND로 나눈다
        .map((t) => t.trim().toLowerCase())
        .filter(Boolean), // 입력 중 남은 빈 용어는 무시
    )
    .filter((g) => g.length > 0);

  if (groups.length === 0) return true; // 빈 검색어는 전부 통과
  return groups.some((g) => g.every((t) => text.includes(t)));
}
