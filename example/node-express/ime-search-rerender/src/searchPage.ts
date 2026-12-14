// DOM 없이 구조만 흉내 낸 입력칸
export class FakeInput extends EventTarget {
  value = '';

  type(text: string): void {
    this.value = text;
    this.dispatchEvent(new Event('input'));
  }
}

export class SearchPage {
  readonly input = new FakeInput(); // 입력칸은 한 번만 만든다
  rows: string[];
  private readonly items: string[];

  constructor(items: string[]) {
    this.items = items;
    this.rows = items;
    this.input.addEventListener('input', () => this.renderRows(this.input.value));
  }

  // 입력할 때는 결과 목록만 갱신한다
  private renderRows(keyword: string): void {
    this.rows = this.items.filter((item) => item.includes(keyword));
  }
}
