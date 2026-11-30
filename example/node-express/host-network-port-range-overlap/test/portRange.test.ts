import test from 'node:test';
import assert from 'node:assert/strict';
import net from 'node:net';
import { portsOf, overlap, nextFreeBase, SPAN } from '../src/portRange.js';

test('기준 포트 하나가 4개 포트를 점유한다', () => {
  assert.deepEqual(portsOf(41447), [41445, 41446, 41447, 41448]);
});

test('기준 포트가 1만 달라도 범위가 겹친다', () => {
  assert.deepEqual(overlap(41447, 41448), [41446, 41447, 41448]);
});

test('범위 길이만큼 띄우면 겹치지 않는다', () => {
  assert.equal(overlap(41447, 41447 + SPAN).length, 0);
  assert.equal(nextFreeBase([41447], 41448), 41451);
});

test('같은 포트를 두 번 열면 EADDRINUSE가 난다', async () => {
  const first = net.createServer();
  await new Promise<void>((resolve) => first.listen(0, resolve));
  const { port } = first.address() as net.AddressInfo;

  const second = net.createServer();
  const err = await new Promise<NodeJS.ErrnoException>((resolve) => {
    second.once('error', resolve);
    second.listen(port);
  });
  assert.equal(err.code, 'EADDRINUSE');

  await new Promise((resolve) => first.close(resolve));
});
