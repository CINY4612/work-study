<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [cookie, http, session, port]
date: 2026-12-01
example: example/node-express/cookie-ignores-port
status: auto
-->

# 쿠키는 포트를 구분하지 않는다

> [!NOTE]
> 쿠키의 범위는 호스트(도메인)와 경로로 정해지고 포트는 보지 않는다. 같은 호스트의 다른 포트 서버에도 같은 쿠키가 전달된다.

> [!WARNING]
> **헷갈린 점** · Domain 없이 발급한 host-only 쿠키는 IP로 접속해도 그 호스트 안에서 동작한다. 반대로 포트가 달라도 서로 덮어쓸 수 있다.

## 📖 자세히

### 왜 이렇게 동작할까
쿠키 명세(RFC 6265)는 쿠키를 저장하고 보낼 때 호스트와 경로, Secure 여부만 비교한다. 포트는 비교 대상이 아니다. 그래서 `http://host:51443`에서 받은 쿠키가 `http://host:52443` 요청에도 붙는다. 한 호스트에서 노드별로 포트만 다르게 서버를 띄우면 세션 쿠키가 노드 사이에 자연스럽게 공유된다.

`Domain` 속성을 생략하면 host-only 쿠키가 되어 발급한 호스트 이름과 정확히 같은 곳에만 보낸다. `Domain=example.com`을 쓰면 하위 도메인까지 퍼진다. IP 주소로 접속하는 개발 환경에는 상위 도메인 개념이 없으므로 host-only가 맞다.

```ts
// 쿠키를 호스트 이름 기준으로만 저장한다. 포트는 키에 넣지 않는다.
const host = new URL(url).hostname; // 포트 제외
jar.set(host, cookie);
```

### 주의점
- 같은 호스트의 서로 다른 앱이 같은 이름의 쿠키(예: `connect.sid`)를 쓰면 서로 덮어쓴다. 포트별로 쿠키 이름을 다르게 하는 것이 안전하다.
- 쿠키가 포트를 구분하지 않는 것과 달리 CORS와 `localStorage`의 출처(origin)는 포트까지 구분한다.

## 🔎 더 공부할 것

- Set-Cookie의 Domain/Path/SameSite - 전달 범위를 정하는 속성 (https://developer.mozilla.org/docs/Web/HTTP/Cookies)
- same-origin과 same-site 차이 - 포트가 구분되는지 여부가 다르다
- 세션 쿠키 이름 분리 - 같은 호스트에서 앱이 여럿일 때

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#cookie` `#http` `#session` `#port` | 2026-12-01 | [예제 보기](../../example/node-express/cookie-ignores-port) |
