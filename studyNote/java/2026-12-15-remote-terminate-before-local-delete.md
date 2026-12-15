<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [resource-leak, cleanup, remote-session, best-effort]
date: 2026-12-15
example: example/java/remote-terminate-before-local-delete
status: auto
-->

# 로컬 정리만 하면 원격에 세션이 남는다

> [!NOTE]
> 원격 서버에 열어 둔 세션은 로컬 맵에서 지우는 것만으로는 닫히지 않는다. 종료 요청을 먼저 보내야 한다.

> [!WARNING]
> **헷갈린 점** · 종료 요청이 실패해도 로컬 정리는 계속해야 해서, 원격 종료는 예외를 삼키는 best-effort로 둔다.

## 📖 자세히

### 왜 이렇게 동작할까
로컬 맵의 세션 객체는 원격 서버 상태의 "복사본"일 뿐이다. 맵에서 remove해도 원격은 세션이 끝났다는 사실을 모른다. 원격이 자체 타임아웃으로 정리하지 않으면 세션이 계속 쌓여 동시 처리 수나 라이센스 한도를 차지한다.

올바른 순서는 (1) 원격에 종료 요청 (2) 실패해도 무시하고 (3) 로컬 삭제다. 반대로 로컬을 먼저 지우면 종료 요청에 필요한 정보를 잃을 수 있다.

```java
public void delete(String id) {
    try {
        remote.terminate(id);      // 원격 세션 먼저 닫기
    } catch (RuntimeException e) {
        // 원격이 죽어 있어도 로컬 정리는 해야 한다
    }
    sessions.remove(id);           // 로컬 정리는 항상 수행
}
```

### 주의
- 로컬 삭제 전용 메서드(`deleteLocalOnly`)와 원격까지 닫는 메서드를 구분해 이름에 드러낸다. 호출하는 쪽이 헷갈리면 누수가 생긴다.
- 원격 종료 실패를 완전히 무시하면 누수를 눈치채기 어려우니 로그는 남긴다.

## 🔎 더 공부할 것

- try-with-resources와 close() - 자원 해제를 구조로 보장하기
- 멱등한 종료 API - 종료를 두 번 보내도 안전하게
- TTL 기반 원격 정리 - 종료 요청이 유실될 때의 안전망

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#resource-leak` `#cleanup` `#remote-session` `#best-effort` | 2026-12-15 | [예제 보기](../../example/java/remote-terminate-before-local-delete) |
