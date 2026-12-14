export type Step = {
  actor: string;
  do: 'click' | 'input' | 'saveValue' | 'open';
  target?: string;
  value?: string;
  url?: string;
  as?: string;
};

// composedPath()처럼 '안쪽 -> 바깥' 순서의 목록에서 실제 조작 대상을 고른다
export function pickTarget(path: { tag: string; id?: string }[]): string {
  const found = path.find((node) => ['button', 'input', 'select', 'a'].includes(node.tag)) ?? path[0];
  return found.id ? `${found.tag}#${found.id}` : found.tag;
}

export class Recorder {
  readonly steps: Step[] = [];
  private paused = false;
  private readonly secrets: Record<string, string>;

  constructor(secrets: Record<string, string> = {}) {
    this.secrets = secrets;
  }

  pause(): void {
    this.paused = true; // 기록만 멈춘다. 지금까지의 단계는 그대로다
  }

  resume(): void {
    this.paused = false;
  }

  record(step: Step): void {
    if (this.paused) return;

    // 비밀 값은 원문 대신 참조 이름으로 저장
    const secret = Object.entries(this.secrets).find(([, real]) => real === step.value);
    const saved = secret ? { ...step, value: `{{${secret[0]}}}` } : step;

    // 같은 칸에 이어서 입력하면 마지막 값만 남긴다
    const last = this.steps.at(-1);
    if (saved.do === 'input' && last?.do === 'input' && last.actor === saved.actor && last.target === saved.target) {
      this.steps[this.steps.length - 1] = saved;
      return;
    }
    this.steps.push(saved);
  }
}
