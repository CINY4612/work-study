import test from "node:test";
import assert from "node:assert/strict";
import { applyPolicy, diagnose, type IceSnapshot, type Candidate } from "../src/iceDiagnosis.js";

const relay: Candidate = { type: "relay", address: "10.0.0.1" };
const host: Candidate = { type: "host", address: "192.168.0.2" };

const base: IceSnapshot = {
  gatheringState: "complete",
  iceConnectionState: "new",
  localCandidates: [relay],
  remoteCandidateCount: 0,
  stunErrorCodes: [],
};

test("relay 정책은 relay 후보만 남긴다", () => {
  assert.deepEqual(applyPolicy("relay", [host, relay]), [relay]);
  assert.deepEqual(applyPolicy("all", [host, relay]), [host, relay]);
});

test("connected면 STUN 701은 무시해도 된다", () => {
  const s = { ...base, iceConnectionState: "connected" as const, stunErrorCodes: [701] };
  assert.equal(diagnose(s), "ignore-stun-701");
});

test("수집은 complete인데 new에 머물고 상대 후보가 없다", () => {
  assert.equal(diagnose(base), "no-remote-candidates");
});

test("수집이 끝났는데 내 후보가 없다", () => {
  assert.equal(diagnose({ ...base, localCandidates: [] }), "no-relay-candidate");
});

test("상대 후보가 있는데 checking이면 경로 문제로 본다", () => {
  const s = { ...base, iceConnectionState: "checking" as const, remoteCandidateCount: 2 };
  assert.equal(diagnose(s), "checking-or-failed");
});
