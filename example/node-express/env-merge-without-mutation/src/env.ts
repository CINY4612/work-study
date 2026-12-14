import { parseEnv } from 'node:util';

export function resolveEnv(
  fileText: string,
  serverEnv: Record<string, string | undefined>,
): Record<string, string | undefined> {
  // 새 객체를 만든다. 뒤에 펼친 serverEnv가 같은 이름을 덮어쓴다.
  return { ...parseEnv(fileText), ...serverEnv };
}
