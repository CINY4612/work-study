<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [failover, load-balancing, health-check, nginx]
date: 2026-12-01
example: example/node-express/passive-failover-on-503
status: auto
-->

# 503 응답을 받으면 상대 서버로 넘기고 잠시 제외하기

> [!NOTE]
> 별도 헬스체크 없이 실제 요청의 503 응답을 실패 신호로 쓰는 방식(수동 헬스체크)이다. 실패한 서버로 재시도하고, 일정 시간 후보에서 뺀다.

> [!WARNING]
> **헷갈린 점** · 서버는 스스로 쓸 수 없을 때 죽는 대신 503을 돌려주면 된다. nginx의 `proxy_next_upstream http_503`, `max_fails`, `fail_timeout`이 이 동작이다.

## 📖 자세히

### 왜 이렇게 동작할까
오픈소스 nginx에는 능동 헬스체크(주기적으로 찔러 보기)가 없다. 대신 실제 요청의 결과로 상태를 판단한다.

1. 요청을 한 서버에 보낸다.
2. 응답이 503이면 실패로 기록하고 같은 요청을 다음 서버에 다시 보낸다(`proxy_next_upstream http_503`).
3. 실패가 `max_fails`번 쌓이면 `fail_timeout` 동안 그 서버를 후보에서 뺀다.
4. 시간이 지나면 다시 후보에 넣고, 성공하면 실패 횟수를 초기화한다.

```text
요청 -> A(503) -> B(200)   A는 10초간 제외
요청 -> (A 건너뜀) -> B
10초 후 요청 -> A 재시도
```

```ts
const status = await call(name);
if (status !== 503) return { upstream: name, status }; // 성공은 그대로 반환
this.recordFailure(name);                              // 실패 기록 후 다음 후보로
```

### 주의점
- 이 방식은 사용자 요청 하나가 실패를 겪고 나서야 상태를 안다. 멱등하지 않은 요청(POST)을 재시도하면 중복 처리될 수 있어, nginx도 기본적으로 POST 재시도를 막는다.
- 모든 서버가 503이면 호출자에게 503이 그대로 돌아간다.
- 서버가 스스로 "배정에서 빠짐"을 503으로 알리면 별도 헬스체크 장비 없이 장애 서버를 우회시킬 수 있다.

## 🔎 더 공부할 것

- nginx upstream의 max_fails와 fail_timeout - 실패 횟수와 제외 시간 설정
- 능동 헬스체크와 수동 헬스체크 - 감지 속도와 부하가 다르다
- 멱등성과 재시도 - 어떤 요청을 다시 보내도 안전한가

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#failover` `#load-balancing` `#health-check` `#nginx` | 2026-12-01 | [예제 보기](../../example/node-express/passive-failover-on-503) |
