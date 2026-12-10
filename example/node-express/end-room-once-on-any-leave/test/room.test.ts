import test from "node:test";
import assert from "node:assert/strict";
import { Room } from "../src/room.js";

function make(cleanup: () => void = () => {}) {
  let ends = 0;
  const room = new Room(new Set(["phone", "video", "agent"]), cleanup, () => ends++);
  return { room, ends: () => ends };
}

test("핵심 참여자 중 누가 나가도 종료된다", () => {
  for (const id of ["phone", "video", "agent"]) {
    const t = make();
    t.room.leave(id);
    assert.equal(t.ends(), 1);
  }
});

test("핵심이 아닌 참여자는 종료시키지 않는다", () => {
  const t = make();
  t.room.leave("observer");
  assert.equal(t.ends(), 0);
});

test("여러 명이 연달아 나가도 종료는 한 번", () => {
  const t = make();
  t.room.leave("phone");
  t.room.leave("video");
  assert.equal(t.ends(), 1);
});

test("정리가 예외를 던져도 종료는 실행되고 예외는 전달된다", () => {
  const t = make(() => {
    throw new Error("cleanup failed");
  });
  assert.throws(() => t.room.leave("phone"), /cleanup failed/);
  assert.equal(t.ends(), 1);
});
