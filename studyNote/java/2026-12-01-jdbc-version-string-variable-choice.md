<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [jdbc, mariadb, proxy, connector-j]
date: 2026-12-01
example: example/java/jdbc-version-string-variable-choice
status: auto
-->

# 드라이버가 버전 문자열로 고르는 세션 변수

> [!NOTE]
> JDBC 드라이버는 서버가 알려준 버전 문자열만 보고 tx_isolation과 transaction_isolation 중 하나를 골라 조회한다.

> [!WARNING]
> **헷갈린 점** · 프록시가 버전을 대신 알릴 때 MariaDB의 5.5.5- 접두어를 빼면 드라이버가 MySQL 8 계열로 오인해 접속이 실패한다.

## 📖 자세히

### 왜 이렇게 동작할까
접속 직후 JDBC 드라이버(Connector/J)는 서버 핸드셰이크(첫 인사 패킷)에 담긴 버전 문자열을 읽습니다. 그 값으로 서버 종류와 세대를 추정하고, 트랜잭션 격리 수준을 읽을 변수 이름을 정합니다.

1. 서버가 버전 문자열을 보낸다. MariaDB는 옛 MySQL 드라이버와의 호환을 위해 `5.5.5-10.11.18-MariaDB`처럼 `5.5.5-`를 앞에 붙인다.
2. 드라이버는 맨 앞 숫자(5.5)를 보고 MySQL 5.x로 판단해 `tx_isolation`을 쓴다.
3. 프록시(ProxySQL 등)가 버전을 대신 알릴 때 접두어 없이 `10.11.18-MariaDB`를 주면, 드라이버는 10.11을 MySQL 8 이상으로 판단해 `transaction_isolation`을 쓴다.
4. 해당 MariaDB 버전에는 그 변수가 없어서 `Unknown system variable` 오류가 난다.

```text
서버 직접 접속 : 5.5.5-10.11.18-MariaDB -> tx_isolation          -> 성공
프록시 (잘못)  : 10.11.18-MariaDB        -> transaction_isolation -> 실패
프록시 (수정)  : 5.5.5-10.11.18-MariaDB  -> tx_isolation          -> 성공
```

아래 예제는 이 판단을 단순화한 것입니다. 실제 드라이버의 판단 기준은 더 세분화되어 있습니다.

```java
static String variableFor(String advertisedVersion) {
    // 맨 앞 숫자(major)만 본다: 5 -> 옛 이름, 8 이상 -> 새 이름
    int major = Integer.parseInt(advertisedVersion.split("\\.")[0]);
    return major >= 8 ? "transaction_isolation" : "tx_isolation";
}
```

### 주의점
- 프록시 뒤에서만 나는 오류는 서버 문제가 아니라 프록시가 알리는 값 문제일 수 있다.
- 이미 실패한 커넥션 풀은 설정을 고쳐도 다시 읽지 않으니 앱을 재기동한다.
- Node의 `mysql2`처럼 이 변수를 쓰지 않는 클라이언트는 영향이 없을 수 있다.

## 🔎 더 공부할 것

- Connector/J 서버 버전 판별 - 드라이버가 버전별로 분기하는 지점
- MariaDB 버전 문자열 5.5.5- 접두어 - 왜 붙는지
- 커넥션 풀 초기화 - 실패한 풀은 재사용되는지

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#jdbc` `#mariadb` `#proxy` `#connector-j` | 2026-12-01 | [예제 보기](../../example/java/jdbc-version-string-variable-choice) |
