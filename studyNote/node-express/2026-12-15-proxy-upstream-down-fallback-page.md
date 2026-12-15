<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [reverse-proxy, nginx, error-page, 503, websocket]
date: 2026-12-15
example: example/node-express/proxy-upstream-down-fallback-page
status: auto
-->

# 프록시 업스트림 장애 시 안내 페이지 개념 정리

> [!NOTE]
> 리버스 프록시는 업스트림에 접속하지 못할 때(502/503/504)만 직접 준비한 정적 안내 페이지를 내려줄 수 있다.

> [!WARNING]
> **헷갈린 점** · 앱이 내려준 5xx는 그대로 전달하고, 접속 실패만 가로채야 앱의 에러 응답이 안내 페이지에 덮이지 않는다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
리버스 프록시(클라이언트 대신 뒤쪽 서버로 요청을 전달하는 서버, 예: nginx)는 뒤쪽 서버(업스트림)가 모두 죽으면 브라우저에 빈 오류 화면을 보여준다. 이때 프록시가 **정적 HTML 안내 페이지**를 직접 내려주면 사용자는 "지금 이용할 수 없음"이라는 의미 있는 화면을 본다. 업스트림이 죽어 있으므로 안내 페이지는 반드시 프록시 자신이 가진 파일이어야 한다.

### 동작 원리
1. 클라이언트가 프록시로 요청을 보낸다.
2. 프록시가 업스트림으로 연결을 시도한다.
3. 연결 거부(ECONNREFUSED)나 타임아웃이 나면 응답을 한 바이트도 못 받은 상태다.
4. 프록시가 502/503/504를 만들고, 설정된 안내 페이지를 503으로 내려준다.
5. 업스트림이 정상 접속되어 직접 5xx를 보냈다면 프록시는 손대지 않고 그대로 전달한다.

```text
브라우저 -> 프록시 -> 업스트림
                 x 접속 실패  => 프록시가 안내 페이지(503)
                 o 앱이 500   => 그대로 500 전달
```

### 구성 요소/용어 정리
| 항목 | 의미 |
|---|---|
| `error_page 502 503 504 =503 /경로` | 해당 상태 코드가 나면 내부 경로로 넘기고, 최종 상태는 503으로 고정 |
| `proxy_intercept_errors` | 켜면 업스트림이 보낸 4xx/5xx까지 가로챈다. 안 켜면 접속 실패만 처리 |
| `proxy_connect_timeout` | 업스트림 연결 대기 시간. 기본 60초라 안내 페이지가 1분 뒤에야 뜬다 |
| `recursive_error_pages on` | 내부 리다이렉트(다른 location으로 넘긴 요청)에서 난 오류에도 error_page를 적용 |
| `types { ... }` | mime.types를 include하지 않은 설정이면 SVG가 text/plain으로 나가 로고가 안 보인다 |

```nginx
proxy_connect_timeout 3s;
error_page 502 503 504 =503 /__errors/down.html;
location ^~ /__errors/ {
  alias /etc/nginx/error_pages/;
  types { text/html html; image/svg+xml svg; }
  add_header Cache-Control "no-store" always;
}
```

### 코드로 보기
Express 없이 Node 내장 http만으로 같은 동작을 흉내 낸 것이 예제다. 핵심은 `up.on('error')`에서 아직 응답 헤더를 보내지 않았을 때만 안내 페이지로 바꾸는 부분이다.

```ts
const up = http.request({ host, port, path: req.url, method: req.method, headers: req.headers }, (upRes) => {
  res.writeHead(upRes.statusCode ?? 502, upRes.headers); // 앱 응답은 그대로 전달
  upRes.pipe(res);
});
up.on('error', () => {
  if (res.headersSent) return res.destroy(); // 이미 보낸 응답은 못 바꾼다
  res.writeHead(503, { 'content-type': 'text/html; charset=utf-8' });
  res.end(fallbackHtml); // 접속 실패일 때만 안내 페이지
});
```

### 비교
| 방식 | 안내 페이지가 뜨는 경우 |
|---|---|
| 접속 실패만 처리(기본) | 업스트림에 연결 못 할 때 |
| `proxy_intercept_errors on` | 앱이 낸 404/500도 안내 페이지로 덮임 |

### 자주 하는 실수와 주의점
- connect timeout을 줄이지 않으면 서버가 꺼져 있어도 안내 페이지가 1분 뒤에 뜬다. 이 값은 해당 서버의 모든 프록시 연결에 적용된다.
- 안내 페이지의 이미지도 업스트림이 아닌 프록시가 직접 서빙해야 한다. Content-Type이 틀리면 SVG가 깨진다.
- **웹소켓**: 브라우저는 업그레이드 실패의 503 본문을 화면에 보여주지 않고 연결 실패(`onerror`/`onclose`)로만 처리한다. 안내 페이지를 보이려면 클라이언트 JS가 그 시점에 안내 페이지 주소로 직접 이동시켜야 한다.
- 프록시의 TCP 단계(nginx `stream` 블록)는 HTTP가 아니라서 안내 페이지를 줄 수 없다.
- POST 요청도 안내 페이지로 대체되며 응답은 HTML이다. API 클라이언트가 JSON을 기대하면 별도 처리가 필요하다.

### 세션에서 나온 질문 정리
**Q. 업스트림이 낸 에러 페이지도 안내 페이지로 바꿔야 하나?**
A. 보통 아니다. 앱이 의도해서 내려준 에러(업무상 오류 안내 등)가 덮이지 않도록 intercept는 켜지 않는다.

**Q. error_page를 걸었는데 어떤 요청에는 안 나온다.**
A. location이 내부 리다이렉트(error_page로 다른 location에 넘기기 등)를 쓰면 거기서 난 502에는 recursive_error_pages가 필요하다.

**Q. 안내 페이지의 로고 이미지가 안 보인다.**
A. 이미지 요청도 프록시 경로여야 하고, 확장자별 Content-Type이 지정되어 있어야 한다.

**Q. 웹소켓 연결이 막힐 때 안내 페이지가 안 뜨는 이유는?**
A. 브라우저는 WebSocket 핸드셰이크 실패의 응답 본문을 화면에 렌더링하지 않는다.

## 🔎 더 공부할 것

- proxy_next_upstream - 한 업스트림 실패 시 다른 업스트림으로 넘기는 설정
- WebSocket 연결 실패 처리 - onerror/onclose에서 안내 페이지로 이동
- Cache-Control no-store - 장애 안내가 캐시되지 않게 하는 이유
- https://nodejs.org/api/http.html - http.request의 error 이벤트와 타임아웃

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#reverse-proxy` `#nginx` `#error-page` `#503` `#websocket` | 2026-12-15 | [예제 보기](../../example/node-express/proxy-upstream-down-fallback-page) |
