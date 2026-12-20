import test from 'node:test';
import assert from 'node:assert/strict';
import { Shake } from '../src/shake.js';

test('연타 요청은 누적되지 않는다', () => {
  const shake = new Shake(3);
  shake.request(1);
  shake.request(1);
  shake.request(1);
  assert.equal(shake.strength, 1);
});

test('큰 요청도 전체 상한을 넘지 않는다', () => {
  const shake = new Shake(3);
  shake.request(7);
  assert.equal(shake.strength, 3);
});

test('시간이 지나면 줄어들고 0에서 멈춘다', () => {
  const shake = new Shake(3);
  shake.request(2);
  shake.update(0.5, 2);
  assert.equal(shake.strength, 1);
  shake.update(10, 2);
  assert.equal(shake.strength, 0);
});
