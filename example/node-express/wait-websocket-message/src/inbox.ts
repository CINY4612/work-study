import { EventEmitter } from "node:events";

export type Message = { type: string };

/** 소켓에서 받은 메시지를 기록하고, 원하는 종류를 기다린다. */
export class MessageInbox {
  private history: Message[] = [];
  private bus = new EventEmitter();

  // socket.onmessage에서 호출한다
  push(message: Message): void {
    this.history.push(message);
    this.bus.emit("message", message);
  }

  waitFor(type: string, timeoutMs: number): Promise<Message> {
    const found = this.history.find((m) => m.type === type);
    if (found) return Promise.resolve(found); // 먼저 도착한 메시지

    return new Promise((resolve, reject) => {
      const onMessage = (m: Message) => {
        if (m.type !== type) return;
        clearTimeout(timer);
        this.bus.off("message", onMessage);
        resolve(m);
      };
      const timer = setTimeout(() => {
        this.bus.off("message", onMessage);
        const got = this.history.map((m) => m.type).join(", ") || "없음";
        reject(new Error(`${type} 대기 시간 초과. 받은 메시지: ${got}`));
      }, timeoutMs);
      this.bus.on("message", onMessage);
    });
  }
}
