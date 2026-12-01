<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [environment, child_process, docker, shell]
date: 2026-12-01
example: example/node-express/env-export-to-child-process
status: auto
-->

# export하지 않은 셸 변수는 자식 프로세스에 안 넘어간다

> [!NOTE]
> 환경변수는 부모가 자식을 만들 때 복사해 주는 값이라, export하지 않은 셸 변수나 코드 변수는 자식 프로세스에서 보이지 않는다.

> [!WARNING]
> **헷갈린 점** · `docker exec -e VAR`는 값 없이 이름만 쓰면 호스트 환경의 VAR를 전달한다. VAR가 없으면 빈 비밀번호로 접속해 `using password: NO`가 난다.

## 📖 자세히

### 왜 이렇게 동작할까
환경변수는 프로세스마다 따로 가진 문자열 표(복사본)다. 자식 프로세스를 만드는 순간 부모의 표가 복사되고, 그 뒤에는 서로 영향을 주지 않는다. 셸의 `read -rs PW`로 만든 변수는 셸 내부 변수일 뿐이다. `export PW`를 해야 환경변수 표에 들어가 자식(docker CLI)에게 복사된다.

`docker exec -e PW`처럼 이름만 쓰면 docker CLI가 자기 환경에서 PW를 찾아 컨테이너 안으로 넘겨 준다. 호스트에 PW가 없으면 넘길 값이 없고, 클라이언트는 비밀번호 없이 접속을 시도한다. 에러 끝의 `using password: NO`가 그 신호다.

```text
셸(PW 설정+export) -> docker CLI(환경 복사) -> 컨테이너(-e PW로 전달) -> mariadb 클라이언트
   export 안 함 / 새 터미널  => 중간에서 PW가 사라짐
```

```ts
// 자식 프로세스에서 환경변수가 보이는지 확인
const out = spawnSync(process.execPath,
  ["-e", "process.stdout.write(process.env[process.argv[1]] ?? '<unset>')", name],
  { env, encoding: "utf8" }); // env에 없으면 자식은 못 본다
```

### 주의점
- 변수는 그 터미널 세션에만 남는다. 새 터미널을 열면 다시 설정해야 한다.
- 비밀번호를 `-p비번`으로 명령행에 쓰면 프로세스 목록에 노출된다. 환경변수나 입력 프롬프트를 쓴다.
- 컨테이너 이미지의 `MYSQL_ROOT_PASSWORD` 같은 초기화용 변수는 데이터 디렉터리가 비어 있을 때 첫 기동에만 적용된다. 나중에 env 값을 바꿔도 이미 만들어진 계정의 비밀번호는 바뀌지 않는다.

## 🔎 더 공부할 것

- child_process.spawn의 env 옵션 - 기본은 부모 환경 상속, 지정하면 그 객체만 전달
- docker exec -e 와 --env-file - 값을 명령행에 남기지 않는 방법
- MariaDB 컨테이너 초기화 시점 - 환경변수가 적용되는 조건

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#environment` `#child_process` `#docker` `#shell` | 2026-12-01 | [예제 보기](../../example/node-express/env-export-to-child-process) |
