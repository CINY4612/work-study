// 브라우저 없이 '클릭 가능한 대상 찾기' 규칙을 흉내 낸다
export type Box = { id: string; width: number; height: number; children?: Box[] };

// 너비나 높이가 0이면 누를 영역이 없다
export const hasArea = (el: Box): boolean => el.width > 0 && el.height > 0;

// 자신이 0×0이면 자식 중에서 실제 크기가 있는 요소를 찾는다
export function findClickTarget(el: Box): Box | undefined {
  if (hasArea(el)) return el;
  for (const child of el.children ?? []) {
    const target = findClickTarget(child);
    if (target) return target;
  }
  return undefined;
}
