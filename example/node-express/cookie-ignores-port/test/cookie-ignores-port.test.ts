import test from "node:test";
import assert from "node:assert/strict";
import { CookieJar } from "../src/cookieJar.js";

test("다른 포트의 같은 호스트에도 쿠키가 전달된다", () => {
  const jar = new CookieJar();
  jar.setFrom("http://10.0.0.5:51443/login", "sid=abc; Path=/");
  assert.equal(jar.headerFor("http://10.0.0.5:52443/"), "sid=abc");
});

test("호스트가 다르면 전달되지 않는다", () => {
  const jar = new CookieJar();
  jar.setFrom("http://10.0.0.5:51443/", "sid=abc");
  assert.equal(jar.headerFor("http://10.0.0.6:51443/"), "");
});

test("포트만 다른 서버가 같은 이름의 쿠키를 덮어쓴다", () => {
  const jar = new CookieJar();
  jar.setFrom("http://localhost:3000/", "sid=first");
  jar.setFrom("http://localhost:4000/", "sid=second");
  assert.equal(jar.headerFor("http://localhost:3000/"), "sid=second");
});
