<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [docker, port, network-mode-host, eaddrinuse]
date: 2026-11-30
example: example/node-express/host-network-port-range-overlap
status: auto
-->

# host 네트워크에서 인스턴스별 포트 범위 겹침

> [!NOTE]
> host 네트워크 모드의 컨테이너는 호스트 포트를 공유하므로, 인스턴스 하나가 여러 포트를 쓰면 기준 포트를 그 범위 이상 띄워야 한다.

> [!WARNING]
> **헷갈린 점** · 기준 포트가 1 다르다고 안전하지 않다. 먼저 뜬 쪽이 범위 일부를 잡고 있으면 나중 쪽은 EADDRINUSE로 실패하고, 컨테이너는 Up으로 보일 수 있다.

## 📖 자세히

### 왜 겹칠까

Docker의 `network_mode: host`는 컨테이너가 자기 네트워크 공간을 따로 갖지 않고 호스트의 네트워크를 그대로 쓴다는 뜻이다. 포트 매핑(`-p`)도 없고, 컨테이너 둘이 같은 포트를 열면 일반 프로세스 둘이 같은 포트를 여는 것과 똑같이 충돌한다.

문제는 인스턴스 하나가 포트 하나만 쓰지 않을 때 생긴다. 예를 들어 `--port P`를 주면 `P-2, P-1, P, P+1` 네 개를 함께 연다고 하자.

```text
인스턴스 A (P=41447): 41445 41446 41447 41448
인스턴스 B (P=41448):       41446 41447 41448 41449
                            ^^^^^^^^^^^^^^^^^^^ 겹침
```

기준 포트만 다르게 주면 된다고 생각하기 쉽지만 실제로 점유되는 건 범위 전체다. 범위 길이(여기서는 4)보다 가깝게 두면 반드시 겹친다.

### 코드로 보기

```ts
// 기준 포트 하나가 실제로 쓰는 포트 목록
const OFFSETS = [-2, -1, 0, 1];
export const portsOf = (base: number) => OFFSETS.map((o) => base + o);

// 두 인스턴스가 겹치는 포트 (비어 있으면 같이 띄울 수 있다)
export function overlap(a: number, b: number): number[] {
  const used = new Set(portsOf(a));
  return portsOf(b).filter((p) => used.has(p));
}
```

실제 충돌은 이렇게 재현된다. 같은 포트에 두 번째 `listen`을 하면 `EADDRINUSE` 에러가 난다.

### 실패가 눈에 안 띄는 이유

시작 명령이 `setup.sh --port 41447; npm run test; tail -f log`처럼 `;`로 이어져 있으면 앞 단계가 실패해도 다음 명령이 계속 실행된다. 그러면 컨테이너는 `Up`인데 서비스는 안 떠 있는 상태가 된다. 상태 표시만 보지 말고 로그와 실제 포트를 확인해야 한다.

### 자주 하는 실수

- 서비스 이름만 `-41448`로 바꾸고 command 안의 포트 값은 그대로 두기 (복사해 온 설정에서 자주 생긴다)
- 기준 포트를 1씩 올리면 된다고 생각하기. 최소 간격은 범위 길이다
- `Up` 상태를 정상으로 믿기

## 🔎 더 공부할 것

- docker compose network_mode - host와 bridge 모드의 포트 처리 차이
- EADDRINUSE - 포트 점유 확인(netstat, lsof)과 에러 처리
- 셸의 ; 와 && 와 set -e - 앞 단계 실패를 다음 단계에 전파하기

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#docker` `#port` `#network-mode-host` `#eaddrinuse` | 2026-11-30 | [예제 보기](../../example/node-express/host-network-port-range-overlap) |
