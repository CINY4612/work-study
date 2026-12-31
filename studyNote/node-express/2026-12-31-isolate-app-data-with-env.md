<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [child_process, env, testing]
date: 2026-12-31
example: example/node-express/isolate-app-data-with-env
status: auto
-->

# 환경 변수로 실행 데이터 폴더 격리하기

> [!NOTE]
> 프로그램을 시험 실행할 때 자식 프로세스의 APPDATA·HOME을 임시 폴더로 바꾸면 실제 저장 파일을 건드리지 않는다.

> [!WARNING]
> **헷갈린 점** · 코드가 환경 변수로 저장 위치를 정할 때만 통하므로, 파일이 임시 폴더에 생겼는지 확인해야 한다.

## 📖 자세히

### 왜 실제 파일이 안전할까
많은 프로그램은 저장 위치를 코드에 고정하지 않고 **환경 변수**(프로세스가 시작할 때 받는 이름=값 목록)에서 정한다. 자식 프로세스에는 `env` 옵션으로 부모와 다른 목록을 줄 수 있고, 부모의 환경은 그대로다. 그래서 대상 코드를 고치지 않고 저장 위치만 옮길 수 있다.

| 변수 | 주로 쓰는 곳 |
|---|---|
| `APPDATA` | Windows의 앱 데이터 폴더 |
| `USERPROFILE` | Windows의 홈 폴더 (`os.homedir()`) |
| `HOME` | macOS·Linux의 홈 폴더 |

```ts
const dir = mkdtempSync(join(tmpdir(), 'app-data-'));
spawnSync(process.execPath, ['app.js'], {
  // env를 주면 '통째로' 바뀌므로 process.env를 먼저 펼친다
  env: { ...process.env, APPDATA: dir, HOME: dir, USERPROFILE: dir },
});
```

### 주의점
- `env: { APPDATA: dir }`만 주면 `PATH` 같은 나머지 변수가 빠져 실행이 실패할 수 있다.
- OS API로 폴더를 직접 묻거나 절대 경로를 쓰는 프로그램에는 통하지 않는다.
- Linux 앱은 `XDG_DATA_HOME`을 따로 보기도 한다.

## 🔎 더 공부할 것

- https://nodejs.org/api/child_process.html - spawn의 env 옵션은 기본값이 process.env다
- https://nodejs.org/api/os.html - os.homedir()가 OS별로 어떤 변수를 보는지
- 의존성 주입 - 코드를 고칠 수 있다면 저장 경로를 인자로 받는 편이 더 확실하다

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#child_process` `#env` `#testing` | 2026-12-31 | [예제 보기](../../example/node-express/isolate-app-data-with-env) |
