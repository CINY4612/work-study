import { test } from 'node:test';
import assert from 'node:assert/strict';
import { resolveEnv } from '../src/env.js';

test('작업마다 값이 섞이지 않고 process.env는 그대로다', () => {
  const first = resolveEnv('DEMO_USER=alice', {});
  const second = resolveEnv('DEMO_USER=bob', {});

  assert.equal(first.DEMO_USER, 'alice');
  assert.equal(second.DEMO_USER, 'bob');
  assert.equal(process.env.DEMO_USER, undefined);
});

test('같은 이름이면 서버 환경변수가 우선한다', () => {
  const env = resolveEnv('DEMO_USER=file', { DEMO_USER: 'server' });
  assert.equal(env.DEMO_USER, 'server');
});
