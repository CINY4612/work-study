import { spawnSync } from 'node:child_process';

// 부모 환경을 복사한 뒤 저장 위치와 관련된 변수만 바꾼다 (process.env는 그대로)
export function isolatedEnv(dir: string): NodeJS.ProcessEnv {
  return { ...process.env, APPDATA: dir, HOME: dir, USERPROFILE: dir };
}

// 주어진 코드를 격리된 환경의 새 Node 프로세스에서 실행하고 표준 출력을 돌려준다
export function runIsolated(code: string, dir: string): string {
  const result = spawnSync(process.execPath, ['-e', code], {
    env: isolatedEnv(dir),
    encoding: 'utf8',
  });
  if (result.status !== 0) {
    throw new Error(result.stderr);
  }
  return result.stdout;
}
