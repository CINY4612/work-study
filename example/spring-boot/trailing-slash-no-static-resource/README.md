# trailing-slash-no-static-resource

`JDK 21 / Spring Boot / H2 in-memory` · 공통 프로젝트 `example/spring-boot` 의 의존성을 사용합니다.

## ▶ 실행

```bash
cd example/spring-boot
./gradlew :trailing-slash-no-static-resource:bootRun
```

## ✅ 테스트

```bash
cd example/spring-boot
./gradlew :trailing-slash-no-static-resource:test
```

## 📂 구조

```
src/main/java/dev/workhard/slash/BookStatusController.java
src/main/java/dev/workhard/slash/SlashApplication.java
src/test/java/dev/workhard/slash/TrailingSlashTest.java
```

## 📝 관련 노트

- [Spring 6의 trailing slash 불일치와 No static resource](../../../studyNote/spring/2026-12-03-trailing-slash-no-static-resource.md)
