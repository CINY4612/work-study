import type { Step } from './recorder.js';

// {{value.이름}} 을 앞에서 저장한 값으로 바꾼다
export function resolve(text: string, values: Map<string, string>): string {
  return text.replace(/\{\{value\.(\w+)\}\}/g, (_match, name: string) => {
    const value = values.get(name);
    if (value === undefined) throw new Error(`저장한 값이 없음: ${name}`);
    return value;
  });
}

export function replay(
  steps: Step[],
  readClipboard: (actor: string) => string,
  perform: (step: Step) => void,
): void {
  const values = new Map<string, string>(); // 한 번의 실행 동안만 유지
  for (const step of steps) {
    if (step.do === 'saveValue') {
      values.set(step.as!, readClipboard(step.actor));
      continue;
    }
    perform(step.url ? { ...step, url: resolve(step.url, values) } : step);
  }
}
