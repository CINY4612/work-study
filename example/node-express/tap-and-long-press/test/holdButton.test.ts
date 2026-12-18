import assert from 'node:assert/strict';
import { test } from 'node:test';
import { HoldButton } from '../src/holdButton.js';

test('기준 시간 전에 떼면 1칸만 쓴다', () => {
  const button = new HoldButton(3);
  button.press(0);

  assert.equal(button.tick(499), 0);
  assert.equal(button.release(), 1);
  assert.equal(button.charges, 2);
});

test('길게 누르면 전부 쓰고, 뗄 때 다시 실행되지 않는다', () => {
  const button = new HoldButton(3);
  button.press(0);

  assert.equal(button.tick(500), 3);
  assert.equal(button.release(), 0);
});

test('취소하면 아무것도 쓰지 않는다', () => {
  const button = new HoldButton(2);
  button.press(0);
  button.cancel();

  assert.equal(button.tick(1000), 0);
  assert.equal(button.release(), 0);
  assert.equal(button.charges, 2);
});
