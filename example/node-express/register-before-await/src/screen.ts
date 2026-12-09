export type Member = { id: string; linkedTo?: string };

export class Screen {
  links = new Map<string, string>();
  drawnOn: string[] = [];

  constructor(private registerFirst: boolean) {}

  private loadMemberInfo() {
    return new Promise((r) => setTimeout(r, 10)); // 느린 조회 흉내
  }

  async onJoin(p: Member) {
    if (this.registerFirst && p.linkedTo) this.links.set(p.id, p.linkedTo); // 올바른 위치
    await this.loadMemberInfo(); // 여기서 다른 이벤트가 끼어든다
    if (!this.registerFirst && p.linkedTo) this.links.set(p.id, p.linkedTo); // 늦은 위치
  }

  onMedia(id: string) {
    this.drawnOn.push(this.links.get(id) ?? id); // 짝이 있으면 그 타일에 합친다
  }
}
