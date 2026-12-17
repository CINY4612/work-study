import { readFileSync, rmSync } from 'node:fs';

// 시그널 0: 실제로 보내지 않고 "살아 있는지"만 검사한다.
export function isAlive(pid: number): boolean {
  try {
    process.kill(pid, 0);
    return true;
  } catch (e) {
    // EPERM = 살아 있지만 권한이 없다는 뜻이므로 살아 있는 것으로 본다.
    return (e as NodeJS.ErrnoException).code === 'EPERM';
  }
}

export function readPid(file: string): number | null {
  try {
    const n = Number(readFileSync(file, 'utf8').trim());
    return Number.isInteger(n) && n > 0 ? n : null;
  } catch {
    return null; // 파일이 없으면 실행 중이 아니다.
  }
}

export type StopResult = 'not-running' | 'stopped' | 'killed';

export async function stopByPidFile(
  file: string,
  graceMs = 3000,
  pollMs = 50,
): Promise<StopResult> {
  const pid = readPid(file);
  // 파일이 없거나 죽은 PID(stale)면 아무 시그널도 보내지 않고 파일만 정리한다.
  if (pid === null || !isAlive(pid)) {
    rmSync(file, { force: true });
    return 'not-running';
  }
  process.kill(pid, 'SIGTERM'); // 1) 정중한 종료 요청
  const deadline = Date.now() + graceMs;
  while (Date.now() < deadline) {
    if (!isAlive(pid)) {
      rmSync(file, { force: true });
      return 'stopped';
    }
    await new Promise((r) => setTimeout(r, pollMs));
  }
  process.kill(pid, 'SIGKILL'); // 2) 유예 시간 후 강제 종료
  rmSync(file, { force: true });
  return 'killed';
}

// pkill -f 는 명령줄 전체에서 부분 문자열을 찾는다. 같은 규칙을 흉내 낸 함수.
export function matchesPattern(cmdline: string, pattern: string): boolean {
  return cmdline.includes(pattern);
}
