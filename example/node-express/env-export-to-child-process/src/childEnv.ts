import { spawnSync } from "node:child_process";

// 자식 node 프로세스에서 환경변수 name이 보이는지 읽어 온다.
// env를 넘기지 않으면 부모(process.env)를 그대로 상속한다.
export function readInChild(name: string, env?: NodeJS.ProcessEnv): string {
  const code = "process.stdout.write(process.env[process.argv[1]] ?? '<unset>')";
  const r = spawnSync(process.execPath, ["-e", code, name], {
    env: env ?? process.env,
    encoding: "utf8",
  });
  return r.stdout;
}
