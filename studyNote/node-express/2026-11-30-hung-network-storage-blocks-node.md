<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [nfs, event-loop, fs, timeout, hard-mount]
date: 2026-11-30
example: example/node-express/hung-network-storage-blocks-node
status: auto
-->

# 네트워크 저장소 무응답과 Node 이벤트 루프 정리

> [!NOTE]
> NFS 같은 네트워크 저장소가 응답하지 않으면 동기 fs 호출 하나가 Node 프로세스 전체를 멈추고, 비동기 호출도 스레드 풀이 차면 막힌다.

> [!WARNING]
> **헷갈린 점** · 타임아웃을 걸어도 멈춘 I/O 자체는 끝나지 않고 남아서 쌓이므로, 동시 실행 상한과 로컬 우선 쓰기가 같이 필요하다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
NFS(Network File System)는 원격 저장소를 로컬 폴더처럼 마운트해 쓰는 방식이다. 코드는 평범한 `fs` 호출이지만 실제로는 네트워크를 타므로, 저장소가 응답하지 않으면 호출이 끝나지 않는다. 이때 앱이 어떻게 죽는지 알아야 마운트 옵션과 코드 구조를 고를 수 있다.

### 동작 원리
1. 기본값인 hard mount는 저장소가 응답할 때까지 I/O를 무한정 기다린다. 복구되면 이어서 진행하므로 데이터는 안전하지만, 기다리는 프로세스는 `kill -9`로도 못 죽이는 상태(D state)에 빠질 수 있다.
2. soft mount는 정해진 시간 뒤 I/O 오류(EIO)를 돌려준다. 멈추지는 않지만 쓰기 도중 오류가 나면 파일이 일부만 써지거나, 캐시에만 있던 데이터가 사라질 수 있다.
3. Node는 JS 코드를 이벤트 루프 스레드 하나로 실행한다. `fs.statSync` 같은 동기 호출이 멈추면 그 스레드가 멈추고, 로그인이나 헬스체크 같은 무관한 요청까지 전부 응답하지 못한다.
4. 비동기 `fs.stat`은 libuv 스레드 풀(기본 4개)에서 실행된다. 이벤트 루프는 살아 있지만, 스레드 4개가 모두 멈춘 저장소 호출에 묶이면 이후 파일 작업(DNS 조회 일부 포함)도 대기한다.

```text
요청 -> 이벤트 루프 -> fs.statSync -> (NFS 무응답) -> 루프 정지 -> 모든 요청 정지
요청 -> 이벤트 루프 -> fs.stat    -> 스레드 풀 (4개)  -> 루프는 살아 있음
                                      └ 4개가 다 막히면 이후 파일 작업도 대기
```

### 구성 요소/용어 정리
| 용어 | 뜻 |
|---|---|
| hard mount | 응답할 때까지 무한 대기. 데이터 안전, 가용성 위험 |
| soft mount | 시간 초과 시 EIO. 가용성 좋음, 데이터 손상 위험 |
| D state | 커널 I/O 대기 중이라 시그널로도 못 죽이는 프로세스 상태 |
| libuv 스레드 풀 | 비동기 fs 등을 실제로 실행하는 기본 4개짜리 스레드 묶음 |
| 로컬 우선 쓰기 | 로컬 디스크에 먼저 쓰고 나중에 원격으로 옮기는 방식 |

### 코드로 보기
```ts
// 동기 호출 흉내: 이 시간 동안 이벤트 루프 스레드가 통째로 멈춘다
export function blockingStat(ms: number): string {
  Atomics.wait(new Int32Array(new SharedArrayBuffer(4)), 0, 0, ms);
  return 'done';
}

// 타임아웃은 '기다리기'만 포기할 뿐, 원래 작업을 취소하지 않는다
export async function run<T>(fn: () => Promise<T>, timeoutMs: number): Promise<T> {
  inFlight++;
  const p = fn();
  p.finally(() => inFlight--); // 진짜로 끝나야 자리가 반납된다
  return withTimeout(p, timeoutMs);
}
```

### 비교
| 선택 | 장점 | 가장 큰 단점 |
|---|---|---|
| hard 그대로 | 데이터 안 깨짐 | 무응답 시 서버 전체 정지 가능 |
| hard + 앱에서 I/O 격리 | 정지 범위를 줄임 | 고칠 곳이 많고, 멈춘 스레드는 남음 |
| soft | 멈추지 않음 | 파일이 조용히 깨질 수 있고 시간값 조정이 어려움 |
| 로컬 우선 쓰기 | 실시간 경로가 저장소에 안 기댐 | 아직 못 옮긴 파일이 그 서버에 갇힘, 상태 관리 필요 |

### 자주 하는 실수와 주의점
- 타임아웃을 걸면 해결됐다고 생각한다. 요청은 실패로 돌려줘도 멈춘 호출은 계속 남는다. 그래서 동시 실행 상한(위 `run`의 자리 반납 방식)과 상한 초과 시 즉시 거절이 따로 필요하다.
- soft mount에서 `close()` 시점에야 오류가 나는데 그 오류를 무시한다.
- 동기 fs 호출을 요청 처리 경로에 둔다. 저장소가 정상일 때는 티가 안 나서 장애 때 처음 드러난다.

### 세션에서 나온 질문 정리
**Q. 비동기 fs로 바꾸면 해결되나?**
A. 이벤트 루프 정지는 막지만, 스레드 풀 4개가 막히면 파일 작업은 여전히 대기한다. 상한과 타임아웃이 같이 필요하다.

**Q. 타임아웃이 나면 멈춘 스레드는 풀리나?**
A. 아니다. D state는 중단할 수 없고 저장소가 돌아와야 끝난다. 아래 테스트가 이 점을 확인한다.

**Q. soft mount가 hard보다 안전한가?**
A. 가용성은 낫지만 쓰기 데이터에는 권하지 않는다. 오류를 앱이 처리하도록 바꾸는 비용도 든다.

**Q. 녹화처럼 쓰기가 많은 경로는 어떻게 하나?**
A. 로컬에 먼저 쓰고 나중에 옮기는 방식이 실시간 경로를 보호한다. 다만 조회·업로드 경로는 따로 대책이 필요하다.

## 🔎 더 공부할 것

- libuv thread pool (UV_THREADPOOL_SIZE) - 비동기 fs가 실제로 도는 스레드 수 조절
- worker_threads - 막힐 수 있는 I/O를 별도 스레드로 격리
- https://nodejs.org/api/fs.html - fs 동기/비동기 API 차이
- NFS hard/soft mount 옵션(timeo, retrans) - 시간값이 의미하는 것

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#nfs` `#event-loop` `#fs` `#timeout` `#hard-mount` | 2026-11-30 | [예제 보기](../../example/node-express/hung-network-storage-blocks-node) |
