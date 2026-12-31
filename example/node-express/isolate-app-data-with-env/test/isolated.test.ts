import { test } from 'node:test';
import assert from 'node:assert/strict';
import { existsSync, mkdtempSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { runIsolated } from '../src/isolated.js';

// 저장 위치를 APPDATA에서 정하는 '대상 프로그램' 역할
const saveTodo = `
  const fs = require('node:fs');
  const path = require('node:path');
  fs.writeFileSync(path.join(process.env.APPDATA, 'todo.json'), '[]');
`;

test('자식 프로세스는 임시 폴더에 저장하고 부모 환경은 그대로다', () => {
  const dir = mkdtempSync(join(tmpdir(), 'app-data-'));
  const before = process.env.APPDATA;
  try {
    runIsolated(saveTodo, dir);

    assert.ok(existsSync(join(dir, 'todo.json'))); // 실제로 옮겨졌는지 확인
    assert.equal(process.env.APPDATA, before);
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});

test('os.homedir()도 임시 폴더를 가리킨다', () => {
  const dir = mkdtempSync(join(tmpdir(), 'app-data-'));
  try {
    const home = runIsolated("process.stdout.write(require('node:os').homedir())", dir);

    assert.equal(home, dir);
  } finally {
    rmSync(dir, { recursive: true, force: true });
  }
});
