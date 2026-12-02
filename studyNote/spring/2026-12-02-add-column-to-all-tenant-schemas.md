<!-- meta (read by scripts, hidden on GitHub)
category: spring
tags: [migration, schema, jdbc, information-schema, idempotent]
date: 2026-12-02
example: example/spring-boot/add-column-to-all-tenant-schemas
status: auto
-->

# 테넌트 스키마 전체에 컬럼을 멱등하게 추가

> [!NOTE]
> 스키마가 여러 개면 information_schema로 테이블·컬럼 유무를 확인한 뒤 ALTER해야 여러 번 돌려도 안전하다.

> [!WARNING]
> **헷갈린 점** · 컬럼을 NULL 허용으로 추가하면 기존 행은 NULL로 남고, 앱보다 컬럼이 먼저 배포돼야 한다.

## 📖 자세히

### 왜 필요할까
테넌트(고객사)마다 DB 스키마를 따로 두는 구조에서는 컬럼 하나를 추가해도 ALTER를 스키마 수만큼 실행해야 한다. 일부만 적용된 상태에서 다시 돌리면 `Duplicate column` 오류가 나고, 아직 테이블이 없는 스키마에서는 `table not found`로 중단된다. 그래서 **각 스키마마다 "테이블이 있나? 컬럼이 이미 있나?"를 먼저 확인하고 없을 때만 ALTER**하게 만든다. 이렇게 여러 번 실행해도 결과가 같은 성질을 멱등성(idempotent)이라고 한다.

### 동작 순서
1. 대상 스키마 목록을 가져온다 (메타 테이블 조회 등).
2. 스키마별로 `INFORMATION_SCHEMA.TABLES`에서 테이블 존재를 확인한다. 없으면 건너뛴다.
3. `INFORMATION_SCHEMA.COLUMNS`에서 컬럼 존재를 확인한다. 있으면 건너뛴다.
4. 둘 다 통과하면 `ALTER TABLE ... ADD COLUMN`을 실행한다.
5. 스키마별 결과(ADDED / SKIP 사유)를 모아 보여준다.

```java
private boolean exists(String sql, String schema, String table, String column) {
    // 메타데이터 조회는 값 바인딩(?)을 쓴다
    Integer n = column == null
        ? jdbc.queryForObject(sql, Integer.class, schema, table)
        : jdbc.queryForObject(sql, Integer.class, schema, table, column);
    return n != null && n > 0;
}

// DDL의 식별자(스키마/테이블명)는 ?로 바인딩할 수 없다.
// 문자열로 이어 붙이므로 반드시 정규식으로 검증한다.
private static void requireIdentifier(String s) {
    if (!s.matches("[A-Za-z_][A-Za-z0-9_]*")) throw new IllegalArgumentException(s);
}
```

### NULL 허용 vs NOT NULL DEFAULT
| 방식 | 기존 행 | 이후 다른 곳에서 INSERT |
|---|---|---|
| `NULL` 허용 | NULL로 남음 | 컬럼을 몰라도 실패하지 않음 |
| `NOT NULL DEFAULT 'x'` | 'x'로 채워짐 | 마찬가지로 성공 |

기존 행에 의미 있는 값이 꼭 필요하면 DEFAULT를, "새 행부터만 기록하고 아직 아무도 읽지 않는" 값이면 NULL 허용이 안전하다. 큰 테이블의 ALTER는 잠금이 걸리거나 오래 걸릴 수 있으니 사용량이 적은 시간에 돌린다.

### 배포 순서 주의
앱의 INSERT 쿼리가 새 컬럼을 쓰기 시작했는데 DB에 컬럼이 없으면 `Unknown column` 오류가 난다. **DB에 컬럼 추가 → 앱 배포** 순서를 지키고, 새로 만들어지는 테넌트용 스키마 생성 스크립트(DDL)에도 같은 컬럼을 반영해야 한다. 또 `SELECT *`는 컬럼이 늘어도 깨지지 않지만 결과에 한 칸이 더 붙을 뿐이므로, 컬럼 순서에 의존한 코드가 있는지만 확인한다.

## 🔎 더 공부할 것

- Flyway/Liquibase - 마이그레이션 이력 관리와 멱등 보장을 도구에 맡기는 방법
- online DDL (ALGORITHM=INPLACE) - 큰 테이블 ALTER 시 잠금 줄이기
- MyBatis Mapper - XML 쿼리 id와 인터페이스 메서드가 연결되는 방식

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `spring` | `#migration` `#schema` `#jdbc` `#information-schema` `#idempotent` | 2026-12-02 | [예제 보기](../../example/spring-boot/add-column-to-all-tenant-schemas) |
