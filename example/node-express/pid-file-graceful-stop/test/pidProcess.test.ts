import { test } from 'node:test';
import assert from 'node:assert/strict';
import { spawn } from 'node:child_process';
import { once } from 'node:events';
import { existsSync, mkdtempSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { isAlive, matchesPattern, stopByPidFile } from '../src/pidProcess.js';

function tmpPidFile(): string {
  return join(mkdtempSync(join(tmpdir(), 'pid-')), 'app.pid');
}

function startChild(script: string) {
  return spawn(process.execPath, ['-e', script], { stdio: 'ignore' });
}

const KEEP_ALIVE = 'setInterval(() => {}, 1000)';

test('pid 파일의 프로세스만 정상 종료하고 파일을 지운다', async () => {
  const file = tmpPidFile();
  const child = startChild(KEEP_ALIVE);
  const other = startChild(KEEP_ALIVE); // 이름이 비슷한 다른 프로세스
  writeFileSync(file, String(child.pid));
  try {
    const exited = once(child, 'exit');
    assert.equal(await stopByPidFile(file), 'stopped');
    await exited;
    assert.equal(existsSync(file), false);
    assert.equal(isAlive(other.pid!), true); // 다른 프로세스는 그대로
  } finally {
    other.kill('SIGKILL');
    child.kill('SIGKILL');
  }
});

test('pid 파일이 없으면 not-running', async () => {
  assert.equal(await stopByPidFile(tmpPidFile()), 'not-running');
});

test('죽은 PID가 남은 stale 파일은 시그널 없이 정리한다', async () => {
  const file = tmpPidFile();
  const child = startChild('process.exit(0)');
  await once(child, 'exit');
  writeFileSync(file, String(child.pid));
  assert.equal(isAlive(child.pid!), false); // 시그널 0 검사로 죽음을 확인
  assert.equal(await stopByPidFile(file), 'not-running');
  assert.equal(existsSync(file), false);
});

test('짧은 패턴은 이름이 겹치는 프로세스까지 매칭한다', () => {
  const core = 'java -jar /app/libs/aam.jar';
  const kit = 'java -jar /app/aam-testkit/libs/aam-testkit.jar';
  assert.equal(matchesPattern(core, 'aam'), true);
  assert.equal(matchesPattern(kit, 'aam'), true); // 의도치 않게 같이 걸림
  assert.equal(matchesPattern(kit, 'aam-testkit.jar'), true);
  assert.equal(matchesPattern(core, 'aam-testkit.jar'), false);
});

// Windows는 SIGTERM을 무시할 수 없어 이 시나리오를 재현할 수 없다.
test('SIGTERM을 무시하면 유예 후 SIGKILL로 종료한다', { skip: process.platform === 'win32' }, async () => {
  const file = tmpPidFile();
  const child = startChild(`process.on('SIGTERM', () => {}); ${KEEP_ALIVE}`);
  writeFileSync(file, String(child.pid));
  await new Promise((r) => setTimeout(r, 400)); // 핸들러 등록 대기
  const exited = once(child, 'exit');
  assert.equal(await stopByPidFile(file, 300), 'killed');
  await exited;
});
