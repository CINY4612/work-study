# stale-build-cache-invalidation

`JDK 21` · 공통 프로젝트 `example/java` 의 의존성을 사용합니다.

## ✅ 테스트

```bash
cd example/java
./gradlew :stale-build-cache-invalidation:test
```

## 📂 구조

```
src/main/java/dev/workhard/FileCache.java
src/test/java/dev/workhard/FileCacheTest.java
```

## 📝 관련 노트

- [소스는 멀쩡한데 캐시 때문에 나는 오류](../../../studyNote/java/2026-12-18-stale-build-cache-invalidation.md)
