# add-column-to-all-tenant-schemas

`JDK 21 / Spring Boot / H2 in-memory` · 공통 프로젝트 `example/spring-boot` 의 의존성을 사용합니다.

## ▶ 실행

```bash
cd example/spring-boot
./gradlew :add-column-to-all-tenant-schemas:bootRun
```

## ✅ 테스트

```bash
cd example/spring-boot
./gradlew :add-column-to-all-tenant-schemas:test
```

## 📂 구조

```
src/main/java/dev/workhard/migration/ColumnMigrator.java
src/main/java/dev/workhard/migration/MigrationApplication.java
src/test/java/dev/workhard/migration/ColumnMigratorTest.java
```

## 📝 관련 노트

- [테넌트 스키마 전체에 컬럼을 멱등하게 추가](../../../studyNote/spring/2026-12-02-add-column-to-all-tenant-schemas.md)
