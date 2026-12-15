<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [active-active, concurrency, quota, race-condition]
date: 2026-12-15
example: example/java/cluster-wide-concurrency-limit
status: auto
-->

# 다중화 서버의 전체 동시 한도 개념 정리

> [!NOTE]
> 서버 메모리의 개수는 그 서버 몫일 뿐이라, 전체 한도는 노드 합산이나 공유 저장소의 원자적 확보로 지켜야 한다.

> [!WARNING]
> **헷갈린 점** · 합산 후 생성은 동시 요청에 한도를 넘길 수 있다. 엄격한 한도는 확인과 증가를 한 번의 갱신으로 묶는다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
전체 동시 한도는 **모든 서버를 합쳐** 동시에 N개까지만 허용하는 규칙이다(예: 동시 내보내기 작업 10개).

active-active(모든 노드가 동시에 요청을 받는 다중화)에서 각 서버가 자기 메모리의 `map.size()`로 검사하면, 노드마다 10개씩 허용해 4대면 40개까지 열린다. 화면에 보여주는 현재 개수도 일부만 보인다.

### 동작 원리
1. 각 노드는 자기가 처리 중인 작업만 메모리에 가진다.
2. 전체 개수를 알려면 **합산**(모든 노드에 물어 더하기)하거나 **공유 저장소**(DB 등)에 기록해야 한다.
3. 한도 검사는 "확인 -> 생성" 두 단계 사이에 다른 요청이 끼어들 수 있다. 이를 check-then-act 경쟁이라 한다.

```text
요청 A: 개수 조회(9) ------------> 생성 (10)
요청 B:      개수 조회(9) -------------> 생성 (11)  <- 한도 10 초과
```

4. 엄격하게 막으려면 확인과 증가를 **원자적**(중간에 끼어들 수 없는 한 동작)으로 만들고, 실패하면 거절한다.

### 구성 요소/용어 정리
| 용어 | 뜻 |
|---|---|
| fan-out 합산 | 모든 노드에 동시에 물어 결과를 더함 |
| 슬롯 확보(acquire) | 시작 전에 자리 하나를 잡음 |
| 반납(release) | 끝나거나 시작에 실패하면 자리를 돌려줌 |
| fail-open | 확인에 실패하면 허용 |
| fail-closed | 확인에 실패하면 거절 |

### 코드로 보기
카운터 행 하나를 조건부로 갱신하면 DB의 행 잠금이 요청을 한 줄로 세운다.
```java
// used < max 확인과 +1이 UPDATE 한 문장이다
int updated = jdbc.executeUpdate(
    "UPDATE quota SET used = used + 1 WHERE name = 'export' AND used < max_count");
if (updated == 0) {
    throw new IllegalStateException("한도 초과");
}
try {
    startExport();
} catch (RuntimeException e) {
    releaseSlot(); // 시작에 실패하면 반드시 반납
    throw e;
}
```
슬롯에 소유 노드를 함께 기록하면, 죽은 노드의 몫을 한 번에 치울 수 있다.
```java
synchronized boolean tryAcquire(String jobId, String nodeId) {
    if (ownerByJob.containsKey(jobId)) return true; // 재시도해도 두 번 세지 않음
    if (ownerByJob.size() >= max) return false;
    ownerByJob.put(jobId, nodeId);
    return true;
}

synchronized void releaseNode(String nodeId) {
    ownerByJob.values().removeIf(nodeId::equals);   // 장애 노드 정리
}
```

### 비교
| 방식 | 장점 | 주의점 |
|---|---|---|
| 노드별 검사 | 간단 | 전체 한도가 노드 수만큼 늘어남 |
| fan-out 합산 | 스키마 변경 없음, 실제 상태를 읽음 | 동시 요청에 초과 가능, 느린 노드 영향 |
| 공유 저장소 확보 | 한도를 정확히 지킴 | 반납 누락 시 자리가 샘 |

### 자주 하는 실수와 주의점
- `UPDATE job SET active='Y' WHERE id=? AND (SELECT COUNT(*) ...) < max`처럼 **서로 다른 행**을 갱신하면 안전하지 않다. READ COMMITTED(커밋된 값만 읽는 격리 수준)에서는 두 트랜잭션이 상대의 미커밋 변경을 못 보고 둘 다 통과할 수 있다. 같은 카운터 행을 갱신하거나 먼저 잠가야 한다.
- 합산에서 응답 없는 노드를 0으로 치면 사실상 fail-open이다. 화면 표시에는 괜찮아도 한도 검사에는 맞는지 따로 정해야 한다.
- 대시보드의 최대값과 검사의 최대값은 같은 출처에서 읽는다.

### 세션에서 나온 질문 정리
**Q. DB를 바꾸지 않고 전체 개수를 알 수 있나?**
A. 각 노드가 자기 개수를 주는 API를 두고 한 곳에서 병렬 합산한다. 대신 동시 요청에 대한 정확성은 보장되지 않는다.

**Q. 응답 없는 노드는 어떻게 세나?**
A. 그 노드의 작업이 함께 끝난다는 전제가 있으면 0으로 셀 수 있다. 실패한 노드 목록은 따로 남긴다. 네트워크만 끊긴 경우에는 실제보다 적게 센다.

**Q. 합계를 못 구하면?**
A. 한도를 넘기면 안 되는 검사는 거절(fail-closed)하는 쪽이 안전하다.

## 🔎 더 공부할 것

- 트랜잭션 격리 수준과 write skew - 서로 다른 행을 갱신할 때 조건이 깨지는 이유
- SELECT ... FOR UPDATE - 먼저 잠그고 검사하는 방법
- Semaphore - 단일 JVM 안에서 동시 개수를 제한하는 도구

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#active-active` `#concurrency` `#quota` `#race-condition` | 2026-12-15 | [예제 보기](../../example/java/cluster-wide-concurrency-limit) |
