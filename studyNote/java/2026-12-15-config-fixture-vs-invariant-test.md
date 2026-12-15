<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [test, configuration, junit]
date: 2026-12-15
example: example/java/config-fixture-vs-invariant-test
status: auto
-->

# 설정값 테스트와 설정 구조 테스트 분리

> [!NOTE]
> 바인딩 값 검증은 테스트 전용 설정 파일로 하고, 실제 설정 파일은 항상 지켜야 할 규칙만 검증한다.

> [!WARNING]
> **헷갈린 점** · 실제 dev 설정의 서버 수나 주소를 기대값으로 적으면, 코드가 멀쩡해도 설정을 바꿀 때마다 테스트가 깨진다.

## 📖 자세히

### 왜 나눠야 할까
설정 테스트에는 서로 다른 두 가지 질문이 섞이기 쉽다.

| 질문 | 읽을 파일 | 검증 내용 |
|---|---|---|
| 바인딩(파일 값을 객체로 옮기기) 코드가 맞나? | 테스트 전용 설정 | 정확한 값 |
| 배포할 설정에 실수가 없나? | 실제 설정 | 불변 조건(값이 바뀌어도 항상 참인 규칙) |

불변 조건의 예: 내 서버 ID가 노드 목록에 있다, 그룹에 적은 노드가 모두 정의돼 있다.

```java
// 잘못된 예: 운영하면서 바뀌는 값을 고정
assertEquals(2, realConfig.nodes().size());

// 올바른 예: 노드가 몇 개든 성립해야 하는 규칙
assertTrue(realConfig.nodes().containsKey(realConfig.serverId()));
```

## 🔎 더 공부할 것

- Spring Boot @ConfigurationProperties 검증 - 기동 시점에 잘못된 설정을 막는다
- @ParameterizedTest - 모든 프로필에 같은 규칙을 반복 검증

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#test` `#configuration` `#junit` | 2026-12-15 | [예제 보기](../../example/java/config-fixture-vs-invariant-test) |
