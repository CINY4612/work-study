// 모든 측정값이 합격선 이상인지 본다.
export function meetsMinimum(samples: number[], minimum: number): boolean {
  // 측정값이 하나도 없으면 통과로 보지 않는다.
  return samples.length > 0 && samples.every((value) => value >= minimum);
}
