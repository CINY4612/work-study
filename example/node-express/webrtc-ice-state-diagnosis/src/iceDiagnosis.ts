export type CandidateType = "host" | "srflx" | "relay";
export interface Candidate {
  type: CandidateType;
  address: string;
}
export type Policy = "all" | "relay";

// relay 정책이면 TURN 중계 후보만 사용한다 (나머지는 버려진다)
export function applyPolicy(policy: Policy, candidates: Candidate[]): Candidate[] {
  return policy === "relay" ? candidates.filter((c) => c.type === "relay") : candidates;
}

export interface IceSnapshot {
  gatheringState: "new" | "gathering" | "complete"; // 내 후보 수집 단계
  iceConnectionState: "new" | "checking" | "connected" | "failed"; // 연결 시험 단계
  localCandidates: Candidate[];
  remoteCandidateCount: number; // addIceCandidate로 받은 상대 후보 수
  stunErrorCodes: number[];
}

export type Diagnosis =
  | "healthy"
  | "ignore-stun-701"
  | "no-relay-candidate"
  | "no-remote-candidates"
  | "checking-or-failed";

export function diagnose(s: IceSnapshot): Diagnosis {
  if (s.iceConnectionState === "connected") {
    // 연결됐다면 STUN 701은 가상 랜카드 등 일부 후보의 실패일 뿐이다
    return s.stunErrorCodes.includes(701) ? "ignore-stun-701" : "healthy";
  }
  if (s.gatheringState === "complete" && s.localCandidates.length === 0) {
    return "no-relay-candidate";
  }
  // 시험할 짝이 없어 checking으로도 못 가고 new에 머무는 경우
  if (s.iceConnectionState === "new" && s.remoteCandidateCount === 0) {
    return "no-remote-candidates";
  }
  return "checking-or-failed";
}
