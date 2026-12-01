type Opts = { maxFails: number; failTimeoutMs: number };
export type Result = { upstream: string | null; status: number };

// nginx의 max_fails / fail_timeout / proxy_next_upstream http_503 을 단순화한 풀
export class UpstreamPool {
  private state = new Map<string, { fails: number; downUntil: number }>();
  private cursor = 0; // 다음에 먼저 시도할 위치 (라운드 로빈)

  constructor(
    private names: string[],
    private opts: Opts,
    private now: () => number = Date.now, // 테스트에서 시계를 주입
  ) {
    for (const n of names) this.state.set(n, { fails: 0, downUntil: 0 });
  }

  async request(call: (name: string) => Promise<number>): Promise<Result> {
    const n = this.names.length;
    for (let i = 0; i < n; i++) {
      const idx = (this.cursor + i) % n;
      const name = this.names[idx];
      const s = this.state.get(name)!;
      if (s.downUntil > this.now()) continue; // 제외 시간 중이면 건너뜀
      const status = await call(name);
      if (status !== 503) {
        s.fails = 0; // 성공하면 실패 횟수 초기화
        this.cursor = (idx + 1) % n;
        return { upstream: name, status };
      }
      // 503은 실패로 기록하고 다음 후보로 넘어간다
      s.fails++;
      if (s.fails >= this.opts.maxFails) {
        s.downUntil = this.now() + this.opts.failTimeoutMs;
        s.fails = 0;
      }
    }
    return { upstream: null, status: 503 }; // 전부 실패
  }
}
