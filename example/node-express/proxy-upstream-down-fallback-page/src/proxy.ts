import http from 'node:http';

export interface ProxyOptions {
  upstreamPort: number;
  upstreamHost?: string;
  fallbackHtml: string;
  // 안내 페이지가 쓰는 정적 자산 (경로 -> 타입/내용). 업스트림이 죽어도 프록시가 직접 준다.
  assets?: Record<string, { type: string; body: string }>;
  timeoutMs?: number;
}

export function createProxy(opts: ProxyOptions): http.Server {
  const host = opts.upstreamHost ?? '127.0.0.1';
  return http.createServer((req, res) => {
    const asset = opts.assets?.[req.url ?? ''];
    if (asset) {
      // Content-Type을 직접 지정: 안 하면 SVG 로고가 깨질 수 있다
      res.writeHead(200, { 'content-type': asset.type, 'cache-control': 'no-store' });
      res.end(asset.body);
      return;
    }

    const up = http.request(
      { host, port: opts.upstreamPort, path: req.url, method: req.method, headers: req.headers },
      (upRes) => {
        // 업스트림이 응답했으면 5xx여도 그대로 전달 (intercept 안 함)
        res.writeHead(upRes.statusCode ?? 502, upRes.headers);
        upRes.pipe(res);
      },
    );

    const fallback = () => {
      if (res.headersSent) { res.destroy(); return; } // 이미 보낸 응답은 못 바꾼다
      res.writeHead(503, { 'content-type': 'text/html; charset=utf-8' });
      res.end(opts.fallbackHtml);
    };

    up.on('error', fallback); // 접속 거부/리셋: 응답을 못 받은 경우만 안내 페이지
    up.setTimeout(opts.timeoutMs ?? 3000, () => up.destroy()); // 오래 걸리면 끊고 안내 페이지
    req.pipe(up);
  });
}
