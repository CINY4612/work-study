import { test } from 'node:test';
import assert from 'node:assert/strict';
import { initSafe, initUnsafe, waitCallback } from '../src/setting.js';

test('예외가 나면 unsafe 버전은 콜백을 부르지 않아 멈춘다', async () => {
  const log: string[] = [];
  const result = await waitCallback((cb) => initUnsafe({ rows: [] }, cb, log));
  assert.equal(result, 'timeout');
  assert.equal(log.length, 1); // 에러는 로그에만 남았다
});

test('safe 버전은 설정이 없어도 기본값으로 콜백을 부른다', async () => {
  assert.equal(await waitCallback((cb) => initSafe({ rows: [] }, cb)), 'default');
  assert.equal(await waitCallback((cb) => initSafe({ rows: [{ mode: 'video' }] }, cb)), 'video');
});
