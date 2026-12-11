import express from 'express';

// allowedParents: 이 페이지를 iframe으로 감쌀 수 있는 부모 출처 목록
export function createApp(allowedParents: string[]) {
  const app = express();

  app.use((_req, res, next) => {
    // 브라우저에게 "이 출처의 페이지 안에서만 나를 그려라"라고 알려 준다
    // 이 헤더를 지키는 건 브라우저뿐이고, curl/fetch 같은 HTTP 클라이언트는 무시한다
    const sources = ["'self'", ...allowedParents].join(' ');
    res.setHeader('Content-Security-Policy', `frame-ancestors ${sources}`);
    next();
  });

  app.get('/login', (_req, res) => {
    res.send('<h1>login</h1>');
  });

  return app;
}
