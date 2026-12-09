<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [failover, status-code, sip, error-handling]
date: 2026-12-09
example: example/java/reject-code-decides-failover
status: auto
-->

# 거절 코드로 다른 서버 넘김 여부 정하기

> [!NOTE]
> 어느 서버로 가도 실패할 거절(설정 누락, 사용자 거절)은 486처럼 '넘기지 않는' 코드로 보냅니다. 이 서버만의 고장은 503으로 보내 다른 서버로 넘기게 합니다.

> [!WARNING]
> **헷갈린 점** · 거절하지 않고 응답 없이 두면, 호출한 쪽은 타임아웃까지 기다린 뒤에야 넘어갑니다. 연결이 끊겼을 때는 직접 끊은 것인지 구분해야 합니다.

## 📖 자세히

### 왜 코드를 나누나
호출하는 쪽(예: PBX, 로드밸런서)은 응답 코드를 보고 다음 서버로 넘길지 정합니다.
- **넘겨도 소용없는 실패**: 설정 누락, 없는 그룹, 상대가 거절함. 2번 서버도 같은 결과를 냅니다. 넘기면 발신자만 더 오래 기다립니다. → 486 Busy Here
- **이 서버만의 문제**: 백엔드 접속 불가, 내부 오류. 다른 서버는 될 수 있습니다. → 503 Service Unavailable
- 아무 응답 없이 두는 것이 가장 나쁩니다. 호출한 쪽은 타임아웃(예: 20초)이 지나야 실패로 봅니다.

### 의도한 종료와 끊김 구분
`close()`가 먼저 `connected=false`로 바꾸게 합니다. 그러면 끊김 콜백이 왔을 때 아직 `true`인 경우만 예상치 못한 끊김입니다.
```java
public void close() { connected = false; transport.close(); }
void onDisconnected() {
    if (connected && !answered) reject(503); // 연결 전 갑자기 끊김 → 다른 서버로
}
```

## 🔎 더 공부할 것

- HTTP 503과 Retry-After - HTTP에서도 같은 구분을 쓴다
- 멱등성과 재시도 - 넘겨도 되는 요청인지 판단하는 기준

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#failover` `#status-code` `#sip` `#error-handling` | 2026-12-09 | [예제 보기](../../example/java/reject-code-decides-failover) |
