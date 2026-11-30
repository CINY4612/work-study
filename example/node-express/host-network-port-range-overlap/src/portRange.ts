// 인스턴스 하나가 기준 포트 P 주변의 포트 4개를 함께 쓴다고 가정한다.
export const OFFSETS = [-2, -1, 0, 1] as const;

// 범위 길이 = 인스턴스 사이 최소 간격
export const SPAN = OFFSETS.length;

export function portsOf(base: number): number[] {
  return OFFSETS.map((o) => base + o);
}

// 두 인스턴스가 겹치는 포트. 비어 있으면 같이 띄울 수 있다.
export function overlap(a: number, b: number): number[] {
  const used = new Set(portsOf(a));
  return portsOf(b).filter((p) => used.has(p));
}

// 이미 쓰는 기준 포트들과 겹치지 않는 가장 작은 기준 포트
export function nextFreeBase(used: number[], start: number): number {
  let candidate = start;
  while (used.some((u) => overlap(u, candidate).length > 0)) {
    candidate += 1;
  }
  return candidate;
}
