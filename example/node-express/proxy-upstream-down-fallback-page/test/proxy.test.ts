import { test } from 'node:test';
import assert from 'node:assert/strict';
import http from 'node:http';
import type { AddressInfo } from 'node:net';
import { createProxy } from '../src/proxy.js';

const FALLBACK = '<h1>잠시 이용할 수 없습니다</h1>';

function listen(server: http.Server): Promise<number> {
  return new Promise((resolve) => server.listen(0, '127.0.0.1', () => resolve((server.address() as AddressInfo).port)));
}

// 열었다 닫아서 아무도 듣지 않는 포트를 얻는다 (= 업스트림 다운)
async function deadPort(): Promise<number> {
  const s = http.createServer();
  const port = await listen(s);
  await new Promise((r) => s.close(r));
  return port;
}

async function startProxy(upstreamPort: number) {
  const proxy = createProxy({
    upstreamPort,
    fallbackHtml: FALLBACK,
    assets: { '/__errors/logo.svg': { type: 'image/svg+xml', body: '<svg/>' } },
  });
  const port = await listen(proxy);
  return { proxy, base: `http://127.0.0.1:${port}` };
}

test('업스트림이 죽어 있으면 GET과 POST 모두 503 안내 페이지', async () => {
  const { proxy, base } = await startProxy(await deadPort());
  try {
    const get = await fetch(`${base}/main`);
    assert.equal(get.status, 503);
    assert.equal(await get.text(), FALLBACK);
    const post = await fetch(`${base}/api/x`, { method: 'POST', body: '{}' });
    assert.equal(post.status, 503);
    assert.match(post.headers.get('content-type') ?? '', /text\/html/);
  } finally { proxy.close(); }
});

test('업스트림이 직접 낸 500은 안내 페이지로 바꾸지 않는다', async () => {
  const app = http.createServer((_req, res) => { res.writeHead(500); res.end('app error'); });
  const appPort = await listen(app);
  const { proxy, base } = await startProxy(appPort);
  try {
    const r = await fetch(`${base}/x`);
    assert.equal(r.status, 500);
    assert.equal(await r.text(), 'app error');
  } finally { proxy.close(); app.close(); }
});

test('업스트림이 정상이면 그대로 전달한다', async () => {
  const app = http.createServer((_req, res) => { res.writeHead(200); res.end('ok'); });
  const appPort = await listen(app);
  const { proxy, base } = await startProxy(appPort);
  try {
    const r = await fetch(`${base}/x`);
    assert.equal(r.status, 200);
    assert.equal(await r.text(), 'ok');
  } finally { proxy.close(); app.close(); }
});

test('안내 페이지의 SVG 자산은 업스트림이 죽어도 올바른 타입으로 나간다', async () => {
  const { proxy, base } = await startProxy(await deadPort());
  try {
    const r = await fetch(`${base}/__errors/logo.svg`);
    assert.equal(r.status, 200);
    assert.equal(r.headers.get('content-type'), 'image/svg+xml');
  } finally { proxy.close(); }
});
