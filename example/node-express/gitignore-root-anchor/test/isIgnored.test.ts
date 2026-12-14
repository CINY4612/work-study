import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { mkdirSync, mkdtempSync, rmSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { test } from 'node:test';
import { isIgnored } from '../src/isIgnored.js';

function check(pattern: string): { root: boolean; nested: boolean } {
  const repo = mkdtempSync(join(tmpdir(), 'ignore-'));
  try {
    execFileSync('git', ['init', '-q'], { cwd: repo });
    writeFileSync(join(repo, '.gitignore'), `${pattern}\n`);
    for (const dir of ['results', 'src/results']) {
      mkdirSync(join(repo, dir), { recursive: true });
      writeFileSync(join(repo, dir, 'view.js'), '');
    }
    return { root: isIgnored(repo, 'results/view.js'), nested: isIgnored(repo, 'src/results/view.js') };
  } finally {
    rmSync(repo, { recursive: true, force: true });
  }
}

test('앞에 /가 없으면 하위 폴더까지 무시한다', () => {
  assert.deepEqual(check('results/'), { root: true, nested: true });
});

test('/로 시작하면 루트 폴더만 무시한다', () => {
  assert.deepEqual(check('/results/'), { root: true, nested: false });
});
