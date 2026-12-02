import { test } from 'node:test';
import assert from 'node:assert/strict';
import { matchQuery } from '../src/matchQuery.js';

test('AND는 모든 용어가 있어야 통과한다', () => {
  assert.equal(matchQuery('rm && node', 'RM node task'), true);
  assert.equal(matchQuery('rm && node', 'RM only'), false);
});

test('AND가 OR보다 먼저 계산된다', () => {
  // (rm && node) || cipher
  assert.equal(matchQuery('rm && node || cipher', 'cipher only'), true);
  assert.equal(matchQuery('rm && node || cipher', 'rm only'), false);
});

test('대소문자와 앞뒤 공백은 무시한다', () => {
  assert.equal(matchQuery('  RM  ', 'a rm b'), true);
});

test('빈 검색어와 빈 용어는 결과를 비우지 않는다', () => {
  assert.equal(matchQuery('', 'anything'), true);
  assert.equal(matchQuery('rm &&', 'rm task'), true);
});
