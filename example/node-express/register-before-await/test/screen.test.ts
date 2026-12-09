import { test } from 'node:test';
import assert from 'node:assert/strict';
import { Screen } from '../src/screen.js';

async function scenario(registerFirst: boolean) {
  const s = new Screen(registerFirst);
  const join = s.onJoin({ id: 'video-guest', linkedTo: 'phone-guest' }); // await 하지 않음
  s.onMedia('video-guest'); // 조회가 끝나기 전에 미디어가 먼저 도착
  await join;
  return s.drawnOn;
}

test('await 뒤에 등록하면 먼저 온 미디어가 따로 그려진다', async () => {
  assert.deepEqual(await scenario(false), ['video-guest']);
});

test('await 앞에 등록하면 짝 타일에 합쳐진다', async () => {
  assert.deepEqual(await scenario(true), ['phone-guest']);
});
