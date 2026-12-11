<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [iframe, csp, x-frame-options, curl, browser-security]
date: 2026-12-11
example: example/node-express/frame-ancestors-browser-only
status: auto
-->

# curl은 되는데 iframe에서만 빈 화면인 이유

> [!NOTE]
> frame-ancestors, X-Frame-Options는 브라우저만 지키는 규칙이라 curl은 응답을 그대로 받고 iframe 안의 브라우저만 화면을 막는다.

> [!WARNING]
> **헷갈린 점** · curl -k는 인증서 검증을 건너뛰므로, curl이 성공했다고 브라우저에서도 인증서가 통과한다고 볼 수 없다.

## 📖 자세히

### 왜 curl과 브라우저 결과가 다를까
서버는 두 클라이언트에 똑같은 응답을 보낸다. 다른 점은 받은 쪽이 응답 헤더를 어떻게 쓰느냐다.

1. **curl**: HTTP 클라이언트일 뿐이라 상태 코드와 본문만 받고 끝난다. 보안 헤더는 읽기만 하고 강제하지 않는다.
2. **브라우저**: 응답을 화면에 그리기 전에 보안 정책을 확인한다. 이 페이지를 다른 페이지의 iframe(페이지 안에 다른 페이지를 넣는 틀) 안에 넣는 경우, 아래 헤더 중 하나라도 허용하지 않으면 그리지 않는다.
   - `Content-Security-Policy: frame-ancestors ...`: 이 페이지를 감쌀 수 있는 부모 출처(origin, 스킴+호스트+포트) 목록. 지금 권장하는 방식이다.
   - `X-Frame-Options: DENY | SAMEORIGIN`: 예전 방식이다. 두 헤더가 다 있으면 브라우저는 frame-ancestors를 따른다.
3. 차단되면 대부분 **경고 없이 빈 화면**이 된다. 이유는 개발자도구 콘솔에서 볼 수 있다.

인증서도 같다. `curl -k`(`--insecure`)는 인증서 검증을 끈다. 주소창에서 직접 열면 "안전하지 않음" 경고라도 뜬다. 하지만 iframe, 팝업 안의 요청, `wss://` 연결에서는 사용자가 예외를 승인할 화면이 없어서 그냥 실패한다. 그래서 curl을 다시 확인할 때는 `-k`를 빼고 실행해야 브라우저와 같은 조건이 된다.

```ts
// 서버: 이 페이지를 iframe에 넣어도 되는 부모 출처를 브라우저에 알려 준다
app.use((_req, res, next) => {
  // 'self' = 같은 출처, 그 뒤에 허용할 부모 출처를 나열한다
  res.setHeader('Content-Security-Policy',
    "frame-ancestors 'self' https://portal.example.com");
  next();
});
// curl → 200 + 본문을 정상으로 받는다 (헤더는 무시)
// 브라우저에서 https://other.example.com 페이지의 iframe으로 열면 → 빈 화면
```

### 원인을 좁히는 순서
- `-k` 없이 curl을 실행해 본다. 실패하면 인증서 문제다(자체 서명, 도메인 불일치, 중간 인증서 누락).
- `curl -I`로 응답 헤더에서 frame-ancestors와 X-Frame-Options를 확인한다.
- curl을 실행한 곳과 브라우저가 있는 곳이 같은 네트워크인지도 확인한다. 서버가 127.0.0.1에만 바인딩되어 있으면 서버 안에서만 접속된다.

## 🔎 더 공부할 것

- https://developer.mozilla.org/en-US/docs/Web/HTTP/Headers/Content-Security-Policy/frame-ancestors - frame-ancestors 문법과 X-Frame-Options와의 우선순위
- CORS - 이것도 브라우저만 강제하는 규칙이라 curl에서는 재현되지 않는다
- Mixed Content - https 페이지 안에서 http 리소스를 불러올 때 브라우저가 막는 이유
- listen 주소 127.0.0.1 vs 0.0.0.0 - 서버 안에서만 접속되는 원인

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#iframe` `#csp` `#x-frame-options` `#curl` `#browser-security` | 2026-12-11 | [예제 보기](../../example/node-express/frame-ancestors-browser-only) |
