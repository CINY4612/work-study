import test from 'node:test';
import assert from 'node:assert/strict';
import { mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { commitOnly, git } from '../src/git.js';

test('경로를 지정하면 남이 staged 한 파일은 커밋되지 않는다', () => {
  const dir = mkdtempSync(join(tmpdir(), 'pathspec-'));
  try {
    git(dir, 'init');
    git(dir, 'config', 'user.name', 'tester');
    git(dir, 'config', 'user.email', 'tester@example.com');
    git(dir, 'config', 'commit.gpgsign', 'false');

    writeFileSync(join(dir, 'mine.txt'), '1');
    writeFileSync(join(dir, 'other.txt'), '1');
    git(dir, 'add', '.');
    git(dir, 'commit', '-m', 'init');

    writeFileSync(join(dir, 'mine.txt'), '2');
    writeFileSync(join(dir, 'other.txt'), '2');
    git(dir, 'add', 'other.txt'); // 다른 작업자가 staged 해 둔 상황

    commitOnly(dir, 'mine only', ['mine.txt']);

    assert.equal(git(dir, 'show', '--name-only', '--format=', 'HEAD'), 'mine.txt');
    assert.equal(git(dir, 'diff', '--cached', '--name-only'), 'other.txt');
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});
