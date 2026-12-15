# remote-terminate-before-local-delete

`JDK 21` · 공통 프로젝트 `example/java` 의 의존성을 사용합니다.

## ✅ 테스트

```bash
cd example/java
./gradlew :remote-terminate-before-local-delete:test
```

## 📂 구조

```
src/main/java/dev/workhard/RemoteSessionServer.java
src/main/java/dev/workhard/SessionManager.java
src/test/java/dev/workhard/SessionManagerTest.java
```

## 📝 관련 노트

- [로컬 정리만 하면 원격에 세션이 남는다](../../../studyNote/java/2026-12-15-remote-terminate-before-local-delete.md)
