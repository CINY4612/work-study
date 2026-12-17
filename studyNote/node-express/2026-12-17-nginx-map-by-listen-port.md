<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [nginx, map, proxy, config, routing]
date: 2026-12-17
example: example/node-express/nginx-map-by-listen-port
status: auto
-->

# nginx 한 파일로 포트별 설정 분기 개념 정리

> [!NOTE]
> nginx `map $server_port`로 요청이 들어온 포트에서 사이트를 정하면, 같은 설정 파일을 여러 서버에 그대로 올릴 수 있다.

> [!WARNING]
> **헷갈린 점** · `listen` 포트와 `upstream`의 server 주소는 변수로 받지 못하므로 map만으로는 부족하다. 포트는 모두 열고, 값만 map으로 고른다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
사이트(또는 센터)마다 IP와 포트만 다르고 동작은 같은 reverse proxy(요청을 대신 받아 뒤쪽 서버로 넘겨 주는 서버) 설정이 있다고 하자. 파일을 사이트별로 복사해 두면 한쪽만 고쳐서 동작이 서서히 달라진다. 그래서 동작 코드는 한 파일에 두고, 사이트마다 다른 값은 맨 위 map 블록에만 모은다.

### 동작 원리
1. nginx는 설정을 읽을 때 `listen`에 적힌 포트를 모두 연다. 이 값은 시작 시점에 고정되므로 변수가 들어갈 수 없다.
2. 요청이 들어오면 `$server_port`(요청을 받은 포트) 변수가 채워진다.
3. `map`은 이 변수 값을 보고 새 변수(`$site`)의 값을 정한다. 일치하는 항목이 없으면 `default`를 쓴다.
4. 이후 쿠키 검사, 경로 처리 같은 공통 동작은 `$site`만 보고 분기한다.

```text
요청 → 포트 8001 → map → $site=a → a 풀(노드 1,2)
요청 → 포트 8002 → map → $site=b → b 풀(노드 51,52)
요청 → 그 외 포트 → default → unknown → 거절
```

### 구성 요소/용어 정리
| 요소 | 시작 시 고정? | 변수 사용 | 비고 |
|---|---|---|---|
| `listen` 포트 | 예 | 불가 | 사이트마다 한 줄씩 추가 |
| `upstream` 안의 `server` 주소 | 예 | 불가 | 풀(그룹)을 사이트마다 따로 정의 |
| `map` | 아니오(요청마다 계산) | 가능 | 값 분기의 핵심 |
| `proxy_pass http://$pool` | 요청마다 | 가능 | 변수가 가리키는 이름은 정의된 upstream 그룹이어야 한다 |

### 코드로 보기
```nginx
# 사이트마다 다른 값은 이 블록에만 둔다
map $server_port $site {
    8001    a;
    8002    b;
    default unknown;   # 모르는 포트는 명시적으로 거절하려고
}
map $site $pool {
    a  pool_a;
    b  pool_b;
}
upstream pool_a { server 10.0.0.1:8080; server 10.0.0.2:8080; }
upstream pool_b { server 10.0.1.1:8080; server 10.0.1.2:8080; }

server { listen 8001; listen 8002;   # 포트는 모두 연다
  location / {
    if ($site = unknown) { return 403; }
    proxy_pass http://$pool;        # map이 고른 풀로 전달
  }
}
```
아래는 같은 분기를 TypeScript로 옮겨 테스트로 확인한 모델이다. 핵심은 쿠키에 적힌 노드 번호가 현재 사이트의 풀에 있을 때만 믿는다는 점이다.
```ts
export function pickNode(port: number, cookie?: string, rr = 0) {
  const site = siteByPort(port);
  if (site === 'unknown') return undefined;      // default → 거절
  const nodes = Object.keys(SITES[site]);
  // 다른 사이트의 노드 번호 쿠키는 풀에 없으므로 무시
  if (cookie && nodes.includes(cookie)) return cookie;
  return nodes[rr % nodes.length];               // 지정이 없으면 분산
}
```

### 비교
| 방식 | 장점 | 단점 |
|---|---|---|
| 사이트별 conf 복사 | 단순 | 동작이 따로 놀며 어긋난다 |
| 공통 include + 사이트별 conf | 동작 한 곳 | 파일을 같은 폴더에 함께 배포해야 한다 |
| 한 파일 + map(포트 기준) | 파일 하나를 그대로 배포 | 모든 서버가 다른 사이트 포트도 연다 |

### 자주 하는 실수와 주의점
- map만으로 `listen`이나 upstream 주소를 바꾸려 하면 안 된다. 설정 로드 시점에 이미 정해진다.
- 서버가 다른 사이트의 포트도 열기 때문에, 그 포트를 다른 프로그램이 쓰고 있으면 nginx가 기동에 실패한다. 반영 전에 확인한다.
- 쿠키로 노드를 고정할 때 값을 그대로 믿으면 다른 사이트 값이 섞인다. 반드시 현재 풀에 있는지 검사한다.
- `default`를 빼면 모르는 포트의 변수가 빈 값이 되어 엉뚱한 곳으로 갈 수 있다.
- 한 파일을 합치면 어느 한쪽의 동작이 바뀐다. 담당자에게 알린다.

### 세션에서 나온 질문 정리
- Q. map 값만으로 사이트를 나눌 수 있나? A. 동작 분기는 되지만 listen 포트와 upstream 서버 주소는 변수를 받지 않아서, 그 둘은 사이트마다 한 줄씩 남는다.
- Q. 서버가 어느 사이트인지 어떻게 아나? A. 서버가 아니라 요청이 들어온 포트로 판단한다. 그래서 같은 파일을 어느 서버에 올려도 된다.
- Q. 사이트가 늘면? A. map에 줄을 더하고 upstream과 listen을 하나씩 추가한다.

## 🔎 더 공부할 것

- nginx map 지시어 - default와 정규식 매칭 규칙
- upstream 로드밸런싱(least_conn) - 노드 미지정 요청을 나누는 방식
- 쿠키 기반 sticky routing - 값을 검증하지 않을 때의 위험
- nginx -t - 배포 전 문법 검사

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#nginx` `#map` `#proxy` `#config` `#routing` | 2026-12-17 | [예제 보기](../../example/node-express/nginx-map-by-listen-port) |
