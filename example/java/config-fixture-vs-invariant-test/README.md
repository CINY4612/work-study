# config-fixture-vs-invariant-test

`JDK 21` · 공통 프로젝트 `example/java` 의 의존성을 사용합니다.

## ✅ 테스트

```bash
cd example/java
./gradlew :config-fixture-vs-invariant-test:test
```

## 📂 구조

```
src/main/java/dev/workhard/ClusterConfig.java
src/main/resources/cluster.properties
src/test/java/dev/workhard/ClusterConfigTest.java
src/test/resources/cluster-binding-test.properties
```

## 📝 관련 노트

- [설정값 테스트와 설정 구조 테스트 분리](../../../studyNote/java/2026-12-15-config-fixture-vs-invariant-test.md)
