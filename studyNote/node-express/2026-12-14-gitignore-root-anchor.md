<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [git, gitignore]
date: 2026-12-14
example: example/node-express/gitignore-root-anchor
status: auto
-->

# .gitignore의 results/가 하위 폴더도 막는 이유

> [!NOTE]
> `results/`처럼 앞에 `/`가 없는 패턴은 모든 깊이의 같은 이름 폴더를 무시한다. 루트만 막으려면 `/results/`로 쓴다.

> [!WARNING]
> **헷갈린 점** · 소스 폴더 이름이 겹치면 파일이 커밋에서 조용히 빠진다. `git check-ignore -v 경로`로 어느 규칙에 걸렸는지 확인한다.

## 📖 자세히

### 왜 이렇게 동작할까
`.gitignore` 패턴에서 `/`가 맨 앞이나 중간에 있으면 그 `.gitignore` 위치 기준의 경로로 해석한다. 끝에만 있는 `/`는 '폴더만'이라는 뜻일 뿐이라 위치는 고정되지 않는다.

```gitignore
results/    # results/, src/features/results/ 모두 무시
/results/   # 루트의 results/ 만 무시
```

내 PC에는 파일이 있어 정상 동작하므로, 새로 clone한 곳에서야 누락을 알게 되기 쉽다.

## 🔎 더 공부할 것

- git status --ignored - 무시되고 있는 파일 목록 확인
- git check-ignore -v - 적용된 규칙의 파일과 줄 번호 확인

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#git` `#gitignore` | 2026-12-14 | [예제 보기](../../example/node-express/gitignore-root-anchor) |
