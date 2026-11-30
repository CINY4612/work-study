import { test } from 'node:test';
import assert from 'node:assert/strict';
import {
  blockingStat,
  slowAsyncStat,
  IoGate,
  TimeoutError,
  LocalFirstWriter,
} from '../src/storageGuard.js';

const sleep = (ms: number) => new Promise((r) => setTimeout(r, ms));

test('동기 호출은 10ms 타이머까지 늦춘다', async () => {
  const start = Date.now();
  let firedAt = 0;
  setTimeout(() => { firedAt = Date.now() - start; }, 10);
  blockingStat(80); // 루프가 막혀 타이머가 실행되지 못함
  await sleep(20);
  assert.ok(firedAt >= 70, `firedAt=${firedAt}`);
});

test('비동기 호출은 기다리는 동안 타이머가 제때 실행된다', async () => {
  const start = Date.now();
  let firedAt = 0;
  setTimeout(() => { firedAt = Date.now() - start; }, 10);
  const p = slowAsyncStat(80);
  await sleep(30);
  assert.ok(firedAt > 0 && firedAt < 60, `firedAt=${firedAt}`);
  await p;
});

test('타임아웃이 나도 멈춘 호출은 남고, 상한이 차면 거절한다', async () => {
  const gate = new IoGate(1);
  await assert.rejects(gate.run(() => slowAsyncStat(60), 10), TimeoutError);
  assert.equal(gate.inFlight, 1); // 요청은 실패했지만 실제 작업은 아직 진행 중
  await assert.rejects(gate.run(() => slowAsyncStat(1), 10), /busy/);
  await sleep(80);
  assert.equal(gate.inFlight, 0); // 작업이 끝나야 자리가 돌아온다
});

test('로컬 우선 쓰기는 저장소가 죽어 있는 동안 남겨 두었다가 옮긴다', async () => {
  let storageUp = false;
  const writer = new LocalFirstWriter(async () => {
    if (!storageUp) throw new Error('down');
  });
  writer.write('a.dat');
  writer.write('b.dat');
  await writer.flush();
  assert.deepEqual(writer.pending, ['a.dat', 'b.dat']);
  storageUp = true;
  await writer.flush();
  assert.deepEqual(writer.moved, ['a.dat', 'b.dat']);
  assert.equal(writer.pending.length, 0);
});
