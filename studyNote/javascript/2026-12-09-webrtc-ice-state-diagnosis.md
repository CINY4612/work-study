<!-- meta (read by scripts, hidden on GitHub)
category: javascript
tags: [webrtc, ice, turn, stun, debugging]
date: 2026-12-09
example: example/node-express/webrtc-ice-state-diagnosis
status: auto
-->

# WebRTC ICE 상태로 연결 실패 원인 좁히기

> [!NOTE]
> ICE 후보 수집이 complete여도 연결 상태가 new에 머물면 '상대 후보가 하나도 안 온 것'이고, STUN 701 오류는 연결이 되면 무시해도 된다.

> [!WARNING]
> **헷갈린 점** · iceTransportPolicy: relay면 TURN 후보만 쓰므로 TURN에 닿지 않으면 연결 자체가 실패한다. 상태 두 개(gathering/connection)를 구분해서 보자.

## 📖 자세히

### 한 줄 정의와 왜 필요한지
ICE(Interactive Connectivity Establishment)는 WebRTC에서 두 브라우저(또는 브라우저와 미디어 서버)가 서로 닿는 경로를 찾는 절차다. 경로 후보(candidate)를 각자 모아 교환하고, 짝을 지어 실제로 패킷이 오가는지 시험한다. 연결이 안 될 때 '어느 단계에서 멈췄는지'를 알아야 서버 문제인지 내 PC 문제인지 가를 수 있다.

### 동작 원리
1. 브라우저가 자기 후보를 모은다 (`iceGatheringState`: new → gathering → complete).
2. 후보를 시그널링 채널(WebSocket 등)로 상대에게 보내고, 상대 후보도 받아 `addIceCandidate`로 넣는다.
3. 내 후보 × 상대 후보 짝을 만들어 연결 시험을 한다 (`iceConnectionState`: new → checking → connected / failed).
4. 상대 후보가 하나도 없으면 시험할 짝이 없으므로 `checking`으로도 못 가고 `new`에 머문다.

```text
내 후보 수집(gathering) ──complete──┐
                                      ├─ 짝 만들기 → checking → connected
상대 후보 수신(addIceCandidate) ─────┘        (상대 후보 0개면 new에서 정지)
```

### 구성 요소/용어 정리
| 용어 | 뜻 |
|---|---|
| host 후보 | 내 PC 랜카드의 주소 |
| srflx 후보 | STUN 서버가 알려준 공인 주소 |
| relay 후보 | TURN 서버가 중계해 주는 주소 |
| STUN | 내 공인 주소를 알려주는 서버 |
| TURN | 직접 연결이 안 될 때 트래픽을 대신 중계하는 서버 |
| iceTransportPolicy | `all`이면 모든 후보, `relay`면 relay 후보만 사용 |

### 코드로 보기
```ts
// 정책에 따라 쓸 수 있는 후보만 남긴다
export function applyPolicy(policy: Policy, candidates: Candidate[]): Candidate[] {
  return policy === "relay" ? candidates.filter((c) => c.type === "relay") : candidates;
}

// 상태 조합으로 원인을 좁힌다
export function diagnose(s: IceSnapshot): Diagnosis {
  if (s.iceConnectionState === "connected") {
    return s.stunErrorCodes.includes(701) ? "ignore-stun-701" : "healthy";
  }
  // 수집이 끝났는데 내 후보가 없다 → relay 정책인데 TURN에 못 닿음
  if (s.gatheringState === "complete" && s.localCandidates.length === 0) return "no-relay-candidate";
  // 상대 후보가 하나도 안 왔다 → 서버/시그널링 쪽 문제
  if (s.iceConnectionState === "new" && s.remoteCandidateCount === 0) return "no-remote-candidates";
  return "checking-or-failed";
}
```

### 비교
| 증상 | 의미 | 의심할 곳 |
|---|---|---|
| gathering complete + connection new | 내 후보는 모였고 상대 후보가 없음 | 미디어 서버, 시그널링 전달 |
| 수집 complete + 내 후보 0개 (relay 정책) | TURN에 못 닿음 | TURN 서버, 방화벽 |
| checking 후 failed | 후보는 있으나 짝이 안 맞음 | 포트/방화벽, 네트워크 경로 |
| STUN 701 + connected | 일부 후보(가상 랜카드 등)만 실패 | 무시 가능 |

### 자주 하는 실수와 주의점
- 701(STUN binding request timed out)을 곧바로 장애로 단정한다. WSL/Docker/VPN 같은 가상 랜카드 주소에서는 밖으로 못 나가 흔히 찍히며, 다른 경로로 connected면 정상이다.
- gathering 상태와 connection 상태를 혼동한다. 수집 complete는 '내 쪽 준비 끝'일 뿐 연결 성공이 아니다.
- 같은 PC 두 브라우저로만 시험해 PC 환경 문제와 서버 문제를 구분하지 못한다. 다른 기기나 LTE로 비교하자.

### 세션에서 나온 질문 정리
**Q. 설정은 그대로인데 갑자기 안 되는 건 설정 문제가 아닌가?**
A. 설정이 같아도 서버 프로세스 상태(TURN, 미디어 서버)나 네트워크가 바뀌면 깨진다. 처음부터 안 됐어야 한다는 논리는 성립하지 않는다.

**Q. TURN에는 접속되는데 왜 new에서 멈추나?**
A. TURN 접속은 내 후보 수집이 정상이라는 증거일 뿐이다. 상대(서버) 후보가 안 오면 짝을 못 만든다. `webrtc-internals`에서 `addIceCandidate` 이벤트가 있는지 확인한다.

**Q. 어디부터 확인하나?**
A. ① webrtc-internals의 두 상태 ② 상대 후보 수신 여부(시그널링 로그) ③ 서버 재시작 ④ 다른 기기 비교 순서가 빠르다.

## 🔎 더 공부할 것

- chrome://webrtc-internals - 상태와 후보 이벤트를 눈으로 확인
- Trickle ICE 테스트 - TURN에서 relay 후보가 나오는지 확인
- Trickle ICE와 SDP - 후보를 나중에 나눠 보내는 방식
- developer.mozilla.org RTCPeerConnection.iceConnectionState - 상태 값의 정의

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `javascript` | `#webrtc` `#ice` `#turn` `#stun` `#debugging` | 2026-12-09 | [예제 보기](../../example/node-express/webrtc-ice-state-diagnosis) |
