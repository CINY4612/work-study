import assert from 'node:assert/strict';
import { test } from 'node:test';
import { pickTarget, Recorder } from '../src/recorder.js';
import { replay } from '../src/replay.js';

test('컴포넌트 껍데기가 아니라 안쪽 버튼을 대상으로 고른다', () => {
  const path = [{ tag: 'span' }, { tag: 'button', id: 'order' }, { tag: 'order-widget' }];
  assert.equal(pickTarget(path), 'button#order');
});

test('비밀 값은 참조로 남고, 일시정지 중 조작은 기록하지 않는다', () => {
  const recorder = new Recorder({ 'account.password': 'pw-1234' });
  recorder.record({ actor: 'buyer', do: 'input', target: 'input#pw', value: 'pw-' });
  recorder.record({ actor: 'buyer', do: 'input', target: 'input#pw', value: 'pw-1234' });
  recorder.pause();
  recorder.record({ actor: 'buyer', do: 'click', target: 'button#help' });

  assert.equal(recorder.steps.length, 1);
  assert.equal(recorder.steps[0].value, '{{account.password}}');
});

test('한 참여자가 복사한 값을 다른 참여자가 연다', () => {
  const opened: string[] = [];
  replay(
    [
      { actor: 'seller', do: 'saveValue', as: 'orderLink' },
      { actor: 'buyer', do: 'open', url: '{{value.orderLink}}' },
    ],
    () => 'http://localhost/orders/7',
    (step) => opened.push(`${step.actor} ${step.url}`),
  );
  assert.deepEqual(opened, ['buyer http://localhost/orders/7']);
});

test('저장 단계 없이 값을 쓰면 실패한다', () => {
  assert.throws(
    () => replay([{ actor: 'buyer', do: 'open', url: '{{value.orderLink}}' }], () => '', () => {}),
    /저장한 값이 없음/,
  );
});
