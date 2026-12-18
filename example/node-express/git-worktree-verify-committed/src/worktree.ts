import { execFileSync } from 'node:child_process';
import { mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

// 개인 git 설정(서명, 훅, 줄바꿈 변환)에 영향받지 않게 옵션을 고정한다
const options = [
  '-c', 'user.name=tester',
  '-c', 'user.email=tester@example.com',
  '-c', 'commit.gpgsign=false',
  '-c', 'core.autocrlf=false',
  '-c', 'core.hooksPath=.no-hooks',
];

export function git(cwd: string, ...args: string[]): string {
  return execFileSync('git', [...options, ...args], { cwd, encoding: 'utf8' }).trim();
}

/** HEAD만 임시 폴더에 꺼내 check를 실행하고 정리한다. */
export function withCommittedCopy<T>(repo: string, check: (dir: string) => T): T {
  const parent = mkdtempSync(join(tmpdir(), 'verify-'));
  const dir = join(parent, 'head');
  git(repo, 'worktree', 'add', '--detach', dir, 'HEAD');
  try {
    return check(dir);
  } finally {
    git(repo, 'worktree', 'remove', '--force', dir);
    rmSync(parent, { recursive: true, force: true });
  }
}
