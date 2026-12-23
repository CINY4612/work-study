<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [http, error-handling, failover]
date: 2026-12-23
example: example/java/check-result-code-in-body
status: auto
-->

# HTTP 200 응답 속의 실패 코드 확인

> [!NOTE]
> 실패도 HTTP 200으로 주는 API는 상태 코드만 보면 성공으로 착각하므로 본문의 결과 코드까지 확인한다.

> [!WARNING]
> **헷갈린 점** · 예비 서버로 다시 요청하는 조건도 본문 결과 코드를 포함해야 장애 전환이 동작한다.

## 📖 자세히

HTTP 상태 코드는 전송 결과이고, 본문의 결과 코드는 업무 처리 결과다. API가 둘을 나눠 쓰면 호출하는 쪽은 둘 다 성공일 때만 성공으로 봐야 한다.

```java
record Reply(int status, String code, String url) {
    boolean ok() {
        return status == 200 && "OK".equals(code); // 둘 다 확인
    }
}

Reply reply = primary.get();
if (!reply.ok()) {
    reply = secondary.get(); // status만 봤다면 여기로 오지 않는다
}
```

## 🔎 더 공부할 것

- HTTP 상태 코드 설계 - 업무 오류를 4xx/5xx로 표현할지 정하는 기준
- https://docs.oracle.com/en/java/javase/21/docs/api/java.net.http/java/net/http/HttpClient.html - HttpClient는 4xx/5xx에도 예외를 던지지 않는다

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#http` `#error-handling` `#failover` | 2026-12-23 | [예제 보기](../../example/java/check-result-code-in-body) |
