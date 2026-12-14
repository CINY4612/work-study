<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [env, dotenv, multi-user]
date: 2026-12-14
example: example/node-express/env-merge-without-mutation
status: auto
-->

# process.env를 바꾸지 않고 .env 병합하기

> [!NOTE]
> process.env는 프로세스 전체가 공유한다. 요청마다 다른 .env를 여기에 넣으면 값이 섞이거나 남는다.

> [!WARNING]
> **헷갈린 점** · 파일 값과 서버 환경변수를 새 객체로 합쳐 넘기고, 뒤에 펼친 서버 값이 우선하게 한다.

## 📖 자세히

### 왜 전역에 넣으면 안 될까
`process.env`는 Node 프로세스에 하나뿐인 전역 객체다. 한 서버가 여러 작업 폴더의 작업을 동시에 처리하면, A의 계정을 넣은 뒤 B가 같은 이름을 읽을 수 있다.

```ts
import { parseEnv } from 'node:util'; // .env 문자열을 객체로 바꾼다

const env = {
  ...parseEnv(fileText), // 작업 폴더의 .env
  ...process.env,        // 뒤에 펼친 값이 덮어쓴다
};
runJob(env); // 전역은 그대로, 필요한 곳에 인자로 전달
```

인자로 넘기면 테스트에서도 원하는 값을 바로 넣을 수 있다.

## 🔎 더 공부할 것

- util.parseEnv - Node 내장 .env 파서
- AsyncLocalStorage - 요청별 값을 전역 없이 전달하는 방법
- https://nodejs.org/api/util.html - 공식 문서

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#env` `#dotenv` `#multi-user` | 2026-12-14 | [예제 보기](../../example/node-express/env-merge-without-mutation) |
