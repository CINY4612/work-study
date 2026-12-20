export class Shake {
  private current = 0;

  constructor(private readonly cap: number) {}

  request(strength: number): void {
    // 겹쳐도 누적하지 않는다: 큰 값만 남기고 전체 상한으로 자른다
    this.current = Math.min(this.cap, Math.max(this.current, strength));
  }

  update(seconds: number, decayPerSecond: number): void {
    // 지난 시간에 비례해 줄이고 0 아래로는 내려가지 않는다
    this.current = Math.max(0, this.current - decayPerSecond * seconds);
  }

  get strength(): number {
    return this.current;
  }
}
