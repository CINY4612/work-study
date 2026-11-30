<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [failover, split-brain, witness, self-fencing, high-availability]
date: 2026-11-30
example: example/java/two-node-witness-self-fence
status: auto
-->

# 2노드 DB 장애 판정에 외부 기준점이 필요한 이유

> [!NOTE]
> 노드가 2대뿐이면 상대가 죽은 건지 둘 사이 링크만 끊긴 건지 구분할 수 없어서, 둘 바깥의 기준점(게이트웨이 등)을 세 번째 표로 쓴다.

> [!WARNING]
> **헷갈린 점** · 기준점에 못 닿으면 스스로 쓰기를 막는 시간을 승격 시간보다 짧게 잡아야 Primary가 둘이 되지 않는다.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
split-brain은 연결이 끊긴 두 노드가 서로 상대가 죽었다고 보고 둘 다 Primary(쓰기 담당)가 되어, 쓰기가 두 DB로 갈라지는 사고다. 노드가 2대면 다수결이 성립하지 않으므로, 두 노드 바깥에 있는 기준점(witness: 기본 게이트웨이, 스위치, 공유 저장소처럼 항상 있는 장비)을 세 번째 관찰자로 쓴다.

### 동작 원리
1. 각 노드는 상대 DB와 기준점 여러 개를 주기적으로 확인한다.
2. 기준점 전부에 닿지 않으면 상대가 아니라 내가 고립된 것이다. 일정 시간(예: 5초) 뒤 자기 차단(self-fencing)을 한다. 자기 DB를 읽기 전용으로 바꿔 쓰기를 멈추는 것이다.
3. 기준점에는 닿는데 상대 DB만 일정 시간(예: 10초) 응답이 없으면 상대 장애로 보고 내 Replica를 Primary로 승격한다.
4. 자기 차단 시간 < 승격 시간이어야 한다. 고립된 쪽이 먼저 쓰기를 멈춘 뒤에 반대쪽이 승격하므로 Primary 2개인 순간이 생기지 않는다.

```text
기준점 전부 불통 (5초)            -> 내가 고립 -> 자기 차단 (쓰기 중지)
기준점 OK + 상대 DB 무응답 (10초) -> 상대 장애 -> 내가 승격
기준점 전부 불통이면 승격은 하지 않는다 (둘 다 고립으로 보면 둘 다 차단)
```

### 구성 요소/용어 정리
| 용어 | 뜻 |
|---|---|
| witness(기준점) | 두 노드 바깥에서 도달 가능 여부를 판단하는 기준 장비 |
| self-fencing | 고립됐다고 판단한 노드가 스스로 쓰기를 막는 것 |
| promote | Replica를 Primary로 올리는 것 |
| read_only | DB의 쓰기 차단 플래그. 자기 차단에 흔히 쓴다 |

### 코드로 보기
```java
public Action decide(long peerDownMs, long witnessLostMs, boolean anyWitnessReachable) {
    // 기준점이 하나도 안 닿는다 -> 내가 고립. 승격 후보가 될 수 없다
    if (!anyWitnessReachable && witnessLostMs >= selfFenceAfterMs) {
        return Action.SELF_FENCE;
    }
    // 기준점은 보이는데 상대만 오래 무응답 -> 상대 장애로 판단
    if (anyWitnessReachable && peerDownMs >= promoteAfterMs) {
        return Action.PROMOTE;
    }
    return Action.NONE;
}
```
생성자에서 `selfFenceAfterMs < promoteAfterMs`를 검사해 순서가 뒤집힌 설정을 막는다.

### 비교
| 구성 | 링크만 끊김 | 상대 서버 실제 다운 |
|---|---|---|
| 2노드, 기준점 없음 | 양쪽이 승격해 Primary 2개 | 승격 |
| 2노드, 기준점 있음 | 기준점이 둘 다 닿으면 여전히 한쪽이 승격 (남는 위험) | 승격 |
| 3노드 이상 다수결 | 다수 쪽만 승격 | 다수 쪽 승격 |

### 자주 하는 실수와 주의점
- 기준점을 1개만 두면 그 장비가 죽을 때 두 노드가 모두 고립으로 판단해 쓰기가 전부 멈춘다. 2개 이상 두고 전부 불통일 때만 고립으로 본다.
- 자기 차단 시간을 승격 시간보다 길게 두면 고립된 쪽이 쓰는 동안 반대쪽이 승격한다.
- 두 노드 사이 링크만 끊기고 둘 다 기준점에 닿으면 위 로직은 한쪽이 승격해 Primary가 2개가 된다. 복제 링크를 기준점과 같은 네트워크에 두고, 본딩 등으로 링크 단절 자체를 줄여야 한다.
- 판정 정보를 장애 대상인 DB 안에 저장하지 않는다.

### 세션에서 나온 질문 정리
**Q. 판정 프로세스를 각 서버에 두면 안 되나?**
A. 둘 안에서만 판정하면 링크 단절과 상대 다운이 구분되지 않는다. 판정 근거가 둘 바깥(기준점, 제3 위치)에 있어야 한다.

**Q. 락(과반)으로 두 판정자를 조율하면 해결되나?**
A. DB가 2대면 어떻게 계산해도 한쪽이 깨진다. 살아 있는 쪽 기준 과반은 링크 단절에서 Primary가 둘이 되고, 전체 기준 과반은 실제 다운에서 승격이 막힌다.

**Q. 기준점 장비만 죽으면?**
A. 기준점이 하나뿐이면 양쪽이 모두 자기 차단해 쓰기가 멈춘다. 그래서 여러 개를 두고 모두 불통일 때만 고립으로 본다.

## 🔎 더 공부할 것

- Quorum(과반수) - 노드 3대 이상에서 witness 없이 판정하는 원리
- STONITH / fencing - 이전 Primary를 확실히 차단하는 방법
- GTID 기반 승격 - 승격 전 복제분 적용 여부 확인
- Raft 리더 선출 - 합의 알고리즘이 split-brain을 막는 방식

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#failover` `#split-brain` `#witness` `#self-fencing` `#high-availability` | 2026-11-30 | [예제 보기](../../example/java/two-node-witness-self-fence) |
