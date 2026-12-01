// 브라우저 쿠키 저장소를 흉내 낸 최소 구현: host-only 쿠키만 다룬다.
export class CookieJar {
  // 키는 호스트 이름뿐이다. 포트는 넣지 않는다.
  private store = new Map<string, Map<string, string>>();

  // 응답의 Set-Cookie("name=value; Path=/")를 요청한 URL의 호스트에 저장
  setFrom(url: string, setCookie: string): void {
    const host = new URL(url).hostname; // hostname에는 포트가 없다
    const [pair] = setCookie.split(";");
    const [name, value] = pair.split("=");
    const cookies = this.store.get(host) ?? new Map<string, string>();
    cookies.set(name.trim(), value.trim());
    this.store.set(host, cookies);
  }

  // 요청 URL에 붙을 Cookie 헤더 값
  headerFor(url: string): string {
    const cookies = this.store.get(new URL(url).hostname);
    if (!cookies) return "";
    return [...cookies].map(([k, v]) => `${k}=${v}`).join("; ");
  }
}
