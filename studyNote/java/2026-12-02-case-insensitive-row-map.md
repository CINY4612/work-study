<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [jdbc, map, oracle, mariadb]
date: 2026-12-02
example: example/java/case-insensitive-row-map
status: auto
-->

# 대소문자만 다른 컬럼 키를 한 번에 흡수

> [!NOTE]
> Oracle은 컬럼 키를 대문자, MariaDB 테이블을 소문자로 만들면 키가 달라지므로, 결과 Map을 대소문자 무시 TreeMap으로 감싸면 코드는 그대로 둘 수 있다.

> [!WARNING]
> **헷갈린 점** · HashMap 서브클래스에서 get만 고치면 containsKey나 putAll에서 새는 구멍이 생긴다.

## 📖 자세히

### 왜 이렇게 동작할까
`Map<String,Object>`로 받은 행에서 `row.get("SERVER_ID")`처럼 대문자 키로 읽던 코드가 있는데, DB를 바꾸자 키가 `server_id`로 오는 경우입니다. 코드를 전부 고치는 대신 **경계(결과를 받는 곳)에서 한 번만** 비교 방식을 바꿉니다.

`new TreeMap<>(String.CASE_INSENSITIVE_ORDER)`는 정렬 기준(Comparator)이 같다고 판단하면 같은 키로 취급합니다. 그래서 `get`, `containsKey`, `put` 모두 일관되게 대소문자를 무시합니다.

```java
Map<String, Object> row = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
row.putAll(raw);               // raw의 키가 server_id여도
Object id = row.get("SERVER_ID"); // 대문자로 조회 가능
```

주의: 키 이름은 같고 대소문자만 다르다는 전제입니다. 서로 다른 컬럼이 대소문자만 다르게 있으면 하나로 합쳐집니다.

## 🔎 더 공부할 것

- Comparator와 TreeMap - 키 동등성이 equals가 아닌 비교자로 정해진다
- JDBC ResultSetMetaData.getColumnLabel - 컬럼 라벨 대소문자는 드라이버가 정한다

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#jdbc` `#map` `#oracle` `#mariadb` | 2026-12-02 | [예제 보기](../../example/java/case-insensitive-row-map) |
