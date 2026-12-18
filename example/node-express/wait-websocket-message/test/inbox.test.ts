import { test } from "node:test";
import assert from "node:assert/strict";
import { MessageInbox } from "../src/inbox.js";

test("대기 전에 도착한 메시지도 찾는다", async () => {
  const inbox = new MessageInbox();
  inbox.push({ type: "orderAccepted" });
  assert.equal((await inbox.waitFor("orderAccepted", 50)).type, "orderAccepted");
});

test("나중에 도착하는 메시지를 기다린다", async () => {
  const inbox = new MessageInbox();
  const waiting = inbox.waitFor("orderAccepted", 500);
  setTimeout(() => inbox.push({ type: "orderAccepted" }), 10);
  assert.equal((await waiting).type, "orderAccepted");
});

test("시간 초과 에러에 받은 메시지가 담긴다", async () => {
  const inbox = new MessageInbox();
  inbox.push({ type: "orderRejected" });
  await assert.rejects(inbox.waitFor("orderAccepted", 20), /orderRejected/);
});
