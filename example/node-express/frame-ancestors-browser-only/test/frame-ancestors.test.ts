import { test } from 'node:test';
import assert from 'node:assert/strict';
import type { AddressInfo } from 'node:net';
import { createApp } from '../src/app.js';
import { browserAllowsFrame } from '../src/frame-check.js';

const PAGE = 'https://app.example.com';

test('HTTP 클라이언트는 frame-ancestors가 있어도 본문을 그대로 받는다', async () => {
  const server = createApp(['https://portal.example.com']).listen(0);
  await new Promise((resolve) => server.once('listening', resolve));
  try {
    const { port } = server.address() as AddressInfo;
    const res = await fetch(`http://127.0.0.1:${port}/login`);

    // curl처럼 응답은 성공한다
    assert.equal(res.status, 200);
    assert.match(await res.text(), /login/);

    // 하지만 브라우저라면 허용되지 않은 부모의 iframe 안에서는 그리지 않는다
    const csp = res.headers.get('content-security-policy');
    assert.equal(browserAllowsFrame(csp, null, PAGE, 'https://other.example.com'), false);
    assert.equal(browserAllowsFrame(csp, null, PAGE, 'https://portal.example.com'), true);
    assert.equal(browserAllowsFrame(csp, null, PAGE, PAGE), true); // 'self'
  } finally {
    server.close();
  }
});

test('X-Frame-Options DENY는 같은 출처의 iframe도 막는다', () => {
  assert.equal(browserAllowsFrame(null, 'DENY', PAGE, PAGE), false);
  assert.equal(browserAllowsFrame(null, 'SAMEORIGIN', PAGE, PAGE), true);
  assert.equal(browserAllowsFrame(null, 'SAMEORIGIN', PAGE, 'https://other.example.com'), false);
});

test('frame-ancestors가 있으면 X-Frame-Options보다 우선한다', () => {
  const csp = "frame-ancestors https://portal.example.com";
  assert.equal(browserAllowsFrame(csp, 'DENY', PAGE, 'https://portal.example.com'), true);
});
