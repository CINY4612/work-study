# cluster-wide-concurrency-limit

`JDK 21` · 공통 프로젝트 `example/java` 의 의존성을 사용합니다.

## ✅ 테스트

```bash
cd example/java
./gradlew :cluster-wide-concurrency-limit:test
```

## 📂 구조

```
src/main/java/dev/workhard/NodeLimiter.java
src/main/java/dev/workhard/SlotRegistry.java
src/test/java/dev/workhard/ConcurrencyLimitTest.java
```

## 📝 관련 노트

- [다중화 서버의 전체 동시 한도 개념 정리](../../../studyNote/java/2026-12-15-cluster-wide-concurrency-limit.md)
