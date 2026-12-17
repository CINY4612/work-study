<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [process, pid, signal, sigterm, shell]
date: 2026-12-17
example: example/node-express/pid-file-graceful-stop
status: auto
-->

# pid 파일로 내 프로세스만 정상 종료하기

> [!NOTE]
> 띄울 때 pid를 파일에 남기고 종료할 때 그 pid만 SIGTERM으로 요청하면, 이름이 비슷한 다른 프로세스를 건드리지 않는다.

> [!WARNING]
> **헷갈린 점** · pkill -f 짧은패턴은 명령줄 부분 문자열로 매칭해 엉뚱한 프로세스까지 죽인다. 남은 pid 파일은 kill -0으로 먼저 확인한다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
**pid 파일**은 백그라운드로 띄운 프로세스의 번호(PID, 운영체제가 프로세스에 붙이는 번호)를 적어 둔 작은 파일이다. 종료할 때 "이름으로 찾기" 대신 "기록해 둔 번호로 정확히 지목"하려고 쓴다.

이름으로 찾는 `pkill -f aam`은 **전체 명령줄에 `aam`이 들어 있으면** 모두 대상으로 삼는다. 그래서 `aam.jar`(본체)와 `aam-testkit.jar`(보조 도구)가 함께 종료될 수 있다.

### 동작 원리
1. 시작: 프로세스를 띄우고 그 PID를 파일에 쓴다. (셸에서는 `echo $! > app.pid`)
2. 이미 떠 있는지 확인: 파일의 PID에 **시그널 0**을 보낸다. 시그널 0은 아무 일도 하지 않고 "그 PID가 살아 있고 내가 보낼 권한이 있는가"만 검사한다. (셸의 `kill -0`)
3. 종료 요청: `SIGTERM`을 보낸다. 프로세스가 스스로 정리(연결 닫기, 파일 flush)할 기회를 주는 "정중한 종료 요청"이다.
4. 유예 시간 동안 살아 있는지 주기적으로 확인한다.
5. 시간이 지나도 남아 있으면 `SIGKILL`로 강제 종료한다. 이 시그널은 프로세스가 무시하거나 가로챌 수 없다.
6. 마지막으로 pid 파일을 지운다.

```text
stop 호출
  └─ pid 파일 읽기 ── 없음/죽은 PID ──> not-running (파일 정리)
        │
        └─ 살아 있음 ─> SIGTERM ─> (유예 시간 동안 확인) ─> 내려감 ──> stopped
                                          └─ 안 내려감 ─> SIGKILL ─────> killed
```

### 구성 요소/용어 정리
| 용어 | 뜻 | 왜 필요한가 |
|---|---|---|
| PID | 프로세스 번호 | 이름보다 정확한 지목 수단 |
| 시그널 0 | 존재 검사용 시그널 | 죽은 PID가 남은 pid 파일(stale)을 걸러냄 |
| SIGTERM | 정상 종료 요청 | 정리 작업을 할 기회를 줌 |
| SIGKILL | 강제 종료 | 끝까지 안 죽는 프로세스 마무리 |
| stale pid 파일 | 프로세스는 죽었는데 남은 파일 | 확인 없이 믿으면 엉뚱한 PID를 죽일 수 있음 |

### 코드로 보기
살아 있는지 확인하는 함수다. `EPERM`은 "살아 있지만 내 권한으로는 못 건드린다"는 뜻이라 살아 있는 것으로 본다.
```ts
export function isAlive(pid: number): boolean {
  try {
    process.kill(pid, 0); // 0 = 실제로 보내지 않고 존재만 검사
    return true;
  } catch (e) {
    return (e as NodeJS.ErrnoException).code === 'EPERM';
  }
}
```
종료 흐름이다. 죽은 PID면 아무것도 보내지 않고 파일만 정리한다.
```ts
export async function stopByPidFile(file: string, graceMs = 3000) {
  const pid = readPid(file);
  if (pid === null || !isAlive(pid)) {
    rmSync(file, { force: true });
    return 'not-running';
  }
  process.kill(pid, 'SIGTERM'); // 먼저 정중하게 요청
  const deadline = Date.now() + graceMs;
  while (Date.now() < deadline) {
    if (!isAlive(pid)) { rmSync(file, { force: true }); return 'stopped'; }
    await new Promise((r) => setTimeout(r, 50));
  }
  process.kill(pid, 'SIGKILL'); // 유예 시간이 지나면 강제
  rmSync(file, { force: true });
  return 'killed';
}
```

### 비교
| 방식 | 대상 지정 | 위험 |
|---|---|---|
| `pkill -f 짧은패턴` | 명령줄 부분 문자열 | 이름이 겹치는 다른 프로세스까지 종료 |
| `pkill -f 전체 jar 이름` | 더 긴 문자열 | 덜하지만 경로가 바뀌면 못 찾음 |
| pid 파일 + kill | 기록한 PID | pid 파일이 낡았을 때만 주의(시그널 0으로 검사) |

### 자주 하는 실수와 주의점
- pid 파일이 남아 있다는 이유만으로 "실행 중"이라고 판단한다. 재부팅 후에는 같은 번호를 전혀 다른 프로세스가 쓸 수도 있다.
- 처음부터 `kill -9`를 쓴다. 정리 작업(로그 flush, 연결 해제)이 건너뛰어진다.
- pid 파일 없이 띄운 예전 프로세스는 이 방식으로 못 찾는다. 이번 한 번은 `ps -ef | grep`으로 PID를 확인해 직접 종료해야 한다.
- Windows에서는 `SIGTERM`을 무시할 수 없고 곧바로 강제 종료로 동작한다.

### 세션에서 나온 질문 정리
**Q. 종료 스크립트에서 왜 `pkill -f aam`을 쓰면 안 되나?**
A. `-f`는 명령줄 전체를 부분 문자열로 비교한다. `aam`이 들어간 다른 프로세스도 모두 대상이 된다.

**Q. `kill -0`은 프로세스를 죽이나?**
A. 아니다. 존재와 권한만 검사하고 아무 영향도 주지 않는다.

**Q. 예전에 pid 파일 없이 띄운 프로세스는?**
A. 새 종료 명령으로는 찾을 수 없다. 한 번은 `ps`로 PID를 확인해 직접 종료한다.

## 🔎 더 공부할 것

- SIGTERM 핸들러와 graceful shutdown - 앱이 종료 요청을 받고 연결을 정리하는 방법
- systemd 서비스 - pid 파일을 직접 관리하지 않고 프로세스 수명을 맡기는 방법
- https://nodejs.org/api/process.html#processkillpid-signal - process.kill의 시그널 0 동작

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#process` `#pid` `#signal` `#sigterm` `#shell` | 2026-12-17 | [예제 보기](../../example/node-express/pid-file-graceful-stop) |
