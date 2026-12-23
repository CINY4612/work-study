import { test } from 'node:test';
import assert from 'node:assert/strict';
import { statsFor, type Stats, type Tier } from '../src/benefit.js';

const base: Stats = { points: 100, shippingFee: 3000 };
const silver: Tier = { pointBonus: 20, shippingDiscount: 10 };
const gold: Tier = { pointBonus: 30, shippingDiscount: 20 };

test('등급을 바꾸면 이전 효과 없이 새 효과만 적용된다', () => {
  assert.deepEqual(statsFor(base, gold), { points: 130, shippingFee: 2400 });
});

test('덧적용하면 이전 등급의 효과가 남는다', () => {
  const stacked = statsFor(statsFor(base, silver), gold);
  assert.deepEqual(stacked, { points: 156, shippingFee: 2160 });
});

test('기본값은 바뀌지 않는다', () => {
  statsFor(base, silver);
  assert.deepEqual(base, { points: 100, shippingFee: 3000 });
});
