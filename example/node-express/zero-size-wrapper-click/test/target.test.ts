import { test } from "node:test";
import assert from "node:assert/strict";
import { findClickTarget, hasArea, type Box } from "../src/target.js";

const wrapper: Box = {
  id: "order-area",
  width: 0,
  height: 0,
  children: [{ id: "order-button", width: 120, height: 40 }],
};

test("0×0 래퍼는 클릭 대상이 아니다", () => {
  assert.equal(hasArea(wrapper), false);
});

test("실제 버튼을 찾는다", () => {
  assert.equal(findClickTarget(wrapper)?.id, "order-button");
});
