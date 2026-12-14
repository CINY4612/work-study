import { test } from 'node:test';
import assert from 'node:assert/strict';
import { meetsMinimum } from '../src/threshold.js';

const healthy = [15.6, 14.6, 15.1]; // 15fps 원본의 정상 측정값

test('원본 값과 같은 합격선은 정상 결과도 떨어뜨린다', () => {
  assert.equal(meetsMinimum(healthy, 15), false);
});

test('여유를 둔 합격선은 정상은 통과시키고 저하는 잡는다', () => {
  assert.equal(meetsMinimum(healthy, 12), true);
  assert.equal(meetsMinimum([15.0, 7.2], 12), false);
});
