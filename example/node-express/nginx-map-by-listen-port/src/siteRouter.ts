// nginx의 `map $server_port $site { ... default unknown; }` 를 코드로 옮긴 모델
export const SITES: Record<string, Record<string, string>> = {
  // 사이트 → (노드 번호 → 주소)
  a: { '1': '10.0.0.1:8080', '2': '10.0.0.2:8080' },
  b: { '51': '10.0.1.1:8080', '52': '10.0.1.2:8080' },
};

const PORT_TO_SITE: Record<string, string> = {
  '8001': 'a',
  '8002': 'b',
};

// 요청을 받은 포트로 사이트를 정한다. 모르는 포트는 default(unknown)
export function siteByPort(port: number): string {
  return PORT_TO_SITE[String(port)] ?? 'unknown';
}

// 쿠키로 노드를 고정하되, 현재 사이트 풀에 있는 값만 믿는다
// rr: least_conn 대신 쓰는 단순 분산용 카운터
export function pickNode(port: number, cookie?: string, rr = 0): string | undefined {
  const site = siteByPort(port);
  if (site === 'unknown') return undefined; // 403으로 거절하는 경우
  const nodes = Object.keys(SITES[site]);
  if (cookie && nodes.includes(cookie)) return cookie; // 다른 사이트의 쿠키는 무시됨
  return nodes[rr % nodes.length];
}

export function upstreamOf(port: number, node: string): string | undefined {
  return SITES[siteByPort(port)]?.[node];
}
