import test from "node:test";
import assert from "node:assert/strict";
import { UpstreamPool } from "../src/upstreamPool.js";

function setup(aStatus: { v: number }) {
  let t = 0;
  const calls: string[] = [];
  const pool = new UpstreamPool(["A", "B"], { maxFails: 1, failTimeoutMs: 10_000 }, () => t);
  const call = async (name: string) => {
    calls.push(name);
    return name === "A" ? aStatus.v : 200;
  };
  return { pool, call, calls, advance: (ms: number) => (t += ms) };
}

test("A가 503이면 같은 요청을 B로 넘긴다", async () => {
  const { pool, call, calls } = setup({ v: 503 });
  const r = await pool.request(call);
  assert.deepEqual(r, { upstream: "B", status: 200 });
  assert.deepEqual(calls, ["A", "B"]);
});

test("제외 시간 동안은 A를 시도하지 않고, 지나면 다시 시도한다", async () => {
  const a = { v: 503 };
  const { pool, call, calls, advance } = setup(a);
  await pool.request(call); // A 실패 -> 제외
  calls.length = 0;
  await pool.request(call);
  assert.deepEqual(calls, ["B"]); // A 건너뜀
  advance(10_000);
  a.v = 200; // A 복구
  const r = await pool.request(call);
  assert.equal(r.upstream, "A");
});

test("모두 503이면 503을 돌려준다", async () => {
  const pool = new UpstreamPool(["A", "B"], { maxFails: 1, failTimeoutMs: 1000 }, () => 0);
  const r = await pool.request(async () => 503);
  assert.deepEqual(r, { upstream: null, status: 503 });
});
