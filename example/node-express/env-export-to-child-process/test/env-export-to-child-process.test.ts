import test from "node:test";
import assert from "node:assert/strict";
import { readInChild } from "../src/childEnv.js";

test("코드 안의 지역 변수는 자식에게 보이지 않는다 (export 안 한 셸 변수와 같다)", () => {
  const dbPassword = "secret"; // 환경변수 표에 넣지 않은 값
  assert.equal(dbPassword, "secret");
  delete process.env.TEST_DB_PW;
  assert.equal(readInChild("TEST_DB_PW"), "<unset>");
});

test("환경변수 표에 넣은 값(export)은 자식이 상속한다", () => {
  process.env.TEST_DB_PW = "secret";
  assert.equal(readInChild("TEST_DB_PW"), "secret");
  delete process.env.TEST_DB_PW;
});

test("env를 직접 지정하면 그 객체만 전달된다", () => {
  process.env.TEST_DB_PW = "parent";
  // 부모 값이 아니라 지정한 객체가 기준이다
  assert.equal(readInChild("TEST_DB_PW", {}), "<unset>");
  assert.equal(readInChild("TEST_DB_PW", { TEST_DB_PW: "child" }), "child");
  delete process.env.TEST_DB_PW;
});
