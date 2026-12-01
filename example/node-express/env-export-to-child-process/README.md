# env-export-to-child-process

`Node 22 / TypeScript (tsx)` · 공통 프로젝트 `example/node-express` 의 의존성을 사용합니다.

## ✅ 테스트

```bash
cd example/node-express
npm install
npm run test:one -- "env-export-to-child-process/test/*.test.ts"
```

## 📂 구조

```
src/childEnv.ts
test/env-export-to-child-process.test.ts
```

## 📝 관련 노트

- [export하지 않은 셸 변수는 자식 프로세스에 안 넘어간다](../../../studyNote/node-express/2026-12-01-env-export-to-child-process.md)
