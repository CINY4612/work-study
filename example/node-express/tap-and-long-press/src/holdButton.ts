export const HOLD_MS = 500;

/** 반환값은 이번에 사용한 칸 수(0이면 아무 일도 없음) */
export class HoldButton {
  private startedAt: number | null = null;

  constructor(public charges: number) {}

  press(now: number): number {
    if (this.charges === 1) return this.use(1); // 선택지가 하나면 바로 실행
    if (this.charges > 1) this.startedAt = now;
    return 0;
  }

  // 화면 갱신마다 호출한다
  tick(now: number): number {
    if (this.startedAt === null || now - this.startedAt < HOLD_MS) return 0;
    return this.use(this.charges);
  }

  release(): number {
    // 이미 긴 동작이 실행됐거나 취소됐으면 startedAt이 null이다
    return this.startedAt === null ? 0 : this.use(1);
  }

  cancel(): void {
    this.startedAt = null;
  }

  private use(count: number): number {
    this.startedAt = null;
    this.charges -= count;
    return count;
  }
}
