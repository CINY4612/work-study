import { execFileSync } from 'node:child_process';

export function git(cwd: string, ...args: string[]): string {
  return execFileSync('git', args, { cwd, encoding: 'utf8' }).trim();
}

export function commitOnly(cwd: string, message: string, paths: string[]): void {
  // '--' 뒤의 경로만 커밋한다. 다른 파일의 staged 변경은 index에 남는다
  git(cwd, 'commit', '-m', message, '--', ...paths);
}
