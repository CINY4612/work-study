export type Data = { rows?: { mode: string }[] };

const fetchSetting = (d: Data) => Promise.resolve(d); // 서버 응답 흉내

// 잘못된 예: 예외가 나면 로그만 남고 cb는 불리지 않는다
export function initUnsafe(d: Data, cb: (mode: string) => void, log: string[]) {
  fetchSetting(d)
    .then((res) => cb(res.rows![0].mode)) // rows가 비면 TypeError
    .catch((e: Error) => log.push(e.message));
}

// 올바른 예: 어느 경로든 cb를 반드시 부른다
export function initSafe(d: Data, cb: (mode: string) => void) {
  fetchSetting(d)
    .then((res) => cb(res.rows?.[0]?.mode ?? 'default'))
    .catch(() => cb('default'));
}

// 콜백을 Promise로 감싸고 일정 시간 안에 안 불리면 'timeout'
export function waitCallback(run: (cb: (m: string) => void) => void, ms = 50): Promise<string> {
  return Promise.race([
    new Promise<string>((resolve) => run(resolve)),
    new Promise<string>((resolve) => setTimeout(() => resolve('timeout'), ms)),
  ]);
}
