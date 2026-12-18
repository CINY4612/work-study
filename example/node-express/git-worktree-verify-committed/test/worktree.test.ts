import assert from 'node:assert/strict';
import { existsSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { test } from 'node:test';
import { git, withCommittedCopy } from '../src/worktree.js';

function createRepo(): string {
  const repo = mkdtempSync(join(tmpdir(), 'repo-'));
  git(repo, 'init', '-q');
  writeFileSync(join(repo, 'mine.txt'), 'v1');
  git(repo, 'add', 'mine.txt');
  git(repo, 'commit', '-q', '-m', 'first');
  return repo;
}

test('커밋 안 된 파일은 worktree에 없다', () => {
  const repo = createRepo();
  writeFileSync(join(repo, 'draft.txt'), 'wip');

  withCommittedCopy(repo, (dir) => {
    assert.equal(existsSync(join(dir, 'mine.txt')), true);
    assert.equal(existsSync(join(dir, 'draft.txt')), false);
  });
  assert.equal(existsSync(join(repo, 'draft.txt')), true); // 원래 폴더는 그대로
  rmSync(repo, { recursive: true, force: true });
});

test('경로를 지정한 커밋에는 남이 stage한 파일이 섞이지 않는다', () => {
  const repo = createRepo();
  writeFileSync(join(repo, 'other.txt'), 'someone else');
  git(repo, 'add', 'other.txt');
  writeFileSync(join(repo, 'mine.txt'), 'v2');

  git(repo, 'commit', '-q', '-m', 'mine only', '--', 'mine.txt');

  assert.equal(git(repo, 'show', '--name-only', '--format=', 'HEAD'), 'mine.txt');
  assert.equal(git(repo, 'diff', '--cached', '--name-only'), 'other.txt');
  rmSync(repo, { recursive: true, force: true });
});
