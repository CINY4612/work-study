import { spawnSync } from 'node:child_process';

// git check-ignore: 종료 코드 0이면 무시됨, 1이면 무시되지 않음
export function isIgnored(repo: string, path: string): boolean {
  const result = spawnSync('git', ['check-ignore', '-q', path], { cwd: repo });
  if (result.status !== 0 && result.status !== 1) {
    throw new Error(`git check-ignore 실패: ${result.stderr}`);
  }
  return result.status === 0;
}
