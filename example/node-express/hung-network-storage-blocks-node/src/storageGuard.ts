// 네트워크 저장소 무응답을 흉내 내고, 격리/타임아웃/로컬 우선 쓰기를 보여 준다.

// 동기 fs 호출이 멈춘 저장소에 걸린 상황: 이벤트 루프 스레드가 ms 동안 정지한다.
export function blockingStat(ms: number): string {
  Atomics.wait(new Int32Array(new SharedArrayBuffer(4)), 0, 0, ms);
  return 'done';
}

// 비동기 호출: 기다리는 동안 이벤트 루프는 다른 일을 할 수 있다.
export function slowAsyncStat(ms: number): Promise<string> {
  return new Promise((resolve) => setTimeout(() => resolve('done'), ms));
}

export class TimeoutError extends Error {}

// 기다리기만 포기한다. 원래 Promise(실제 I/O)는 취소되지 않는다.
export function withTimeout<T>(p: Promise<T>, ms: number): Promise<T> {
  return new Promise<T>((resolve, reject) => {
    const timer = setTimeout(() => reject(new TimeoutError('timeout')), ms);
    p.then(
      (v) => { clearTimeout(timer); resolve(v); },
      (e) => { clearTimeout(timer); reject(e); },
    );
  });
}

// 동시에 진행 중인 저장소 호출 수를 제한한다.
export class IoGate {
  inFlight = 0;
  constructor(private readonly max: number) {}

  run<T>(fn: () => Promise<T>, timeoutMs: number): Promise<T> {
    if (this.inFlight >= this.max) {
      return Promise.reject(new Error('busy'));
    }
    this.inFlight++;
    const p = fn();
    // 타임아웃과 무관하게, 실제 작업이 끝나야 자리를 돌려준다.
    p.then(() => { this.inFlight--; }, () => { this.inFlight--; });
    return withTimeout(p, timeoutMs);
  }
}

// 로컬에 먼저 쓰고(pending), 저장소가 살아 있을 때 옮긴다(flush).
export class LocalFirstWriter {
  pending: string[] = [];
  moved: string[] = [];
  constructor(private readonly target: (name: string) => Promise<void>) {}

  write(name: string): void {
    this.pending.push(name);
  }

  async flush(): Promise<void> {
    for (const name of [...this.pending]) {
      try {
        await this.target(name);
      } catch {
        break; // 저장소가 아직 죽어 있으면 남겨 두고 다음 주기에 재시도
      }
      this.pending = this.pending.filter((n) => n !== name);
      this.moved.push(name);
    }
  }
}
