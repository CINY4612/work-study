# release-to-allocating-pool

`JDK 21` · 공통 프로젝트 `example/java` 의 의존성을 사용합니다.

## ✅ 테스트

```bash
cd example/java
./gradlew :release-to-allocating-pool:test
```

## 📂 구조

```
src/main/java/dev/workhard/delegatedpool/Gateway.java
src/test/java/dev/workhard/delegatedpool/GatewayTest.java
```

## 📝 관련 노트

- [위임받은 자원은 빌려준 풀로 반납하기](../../../studyNote/java/2026-12-01-release-to-allocating-pool.md)
