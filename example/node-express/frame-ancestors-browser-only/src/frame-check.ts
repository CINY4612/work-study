// 브라우저가 iframe 안에 페이지를 그릴지 판단하는 과정을 단순하게 흉내 낸 함수
// pageOrigin: iframe 안에 들어갈 페이지의 출처, parentOrigin: 감싸는 부모 페이지의 출처
export function browserAllowsFrame(
  csp: string | null,
  xfo: string | null,
  pageOrigin: string,
  parentOrigin: string,
): boolean {
  // 1) CSP frame-ancestors가 있으면 그것만 본다 (X-Frame-Options보다 우선)
  if (csp) {
    const directive = csp
      .split(';')
      .map((d) => d.trim())
      .find((d) => d.startsWith('frame-ancestors'));
    if (directive) {
      const sources = directive.split(/\s+/).slice(1);
      if (sources.includes("'none'")) return false;
      return sources.some((s) =>
        s === "'self'" ? parentOrigin === pageOrigin : s === parentOrigin,
      );
    }
  }
  // 2) 예전 방식인 X-Frame-Options
  if (xfo) {
    const v = xfo.trim().toUpperCase();
    if (v === 'DENY') return false;
    if (v === 'SAMEORIGIN') return parentOrigin === pageOrigin;
  }
  // 3) 아무 제한이 없으면 허용
  return true;
}
