import { test } from 'node:test';
import assert from 'node:assert/strict';
import { siteByPort, pickNode, upstreamOf } from '../src/siteRouter.js';

test('포트로 사이트가 정해진다', () => {
  assert.equal(siteByPort(8001), 'a');
  assert.equal(siteByPort(8002), 'b');
});

test('모르는 포트는 default(unknown)이라 거절된다', () => {
  assert.equal(siteByPort(9999), 'unknown');
  assert.equal(pickNode(9999), undefined);
});

test('쿠키로 노드가 고정된다', () => {
  assert.equal(pickNode(8001, '2', 0), '2');
  assert.equal(pickNode(8002, '52', 0), '52');
});

test('다른 사이트의 쿠키는 무시하고 자기 풀로 간다', () => {
  // 사이트 a에 b의 노드 번호(51)가 와도 a 풀에서 고른다
  const node = pickNode(8001, '51', 1);
  assert.equal(node, '2');
  assert.equal(upstreamOf(8001, node as string), '10.0.0.2:8080');
});

test('쿠키가 없으면 카운터로 노드를 나눈다', () => {
  assert.equal(pickNode(8001, undefined, 0), '1');
  assert.equal(pickNode(8001, undefined, 1), '2');
});
