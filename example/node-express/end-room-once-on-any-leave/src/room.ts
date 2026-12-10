export class Room {
  private ended = false;

  constructor(
    private critical: Set<string>, // 나가면 방 전체를 끝내야 하는 참여자들
    private cleanup: () => void, // 화면 정리 등 (던질 수 있다)
    private onEnd: () => void, // 실제 종료 처리
  ) {}

  leave(id: string): void {
    if (!this.critical.has(id)) return;
    try {
      this.cleanup();
    } finally {
      // 정리 중 예외가 나도 종료는 보장한다
      this.end();
    }
  }

  end(): void {
    if (this.ended) return; // 여러 경로에서 불려도 한 번만
    this.ended = true;
    this.onEnd();
  }
}
