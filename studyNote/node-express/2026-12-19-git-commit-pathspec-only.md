<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [git, commit, staging]
date: 2026-12-19
example: example/node-express/git-commit-pathspec-only
status: auto
-->

# git commit에 경로를 줘 내 파일만 커밋

> [!NOTE]
> `git commit -m "메시지" -- 파일`은 지정한 파일만 커밋하고, 다른 파일에 staged 해 둔 변경은 그대로 남긴다.

> [!WARNING]
> **헷갈린 점** · 지정한 파일은 staged 부분만이 아니라 작업 폴더의 현재 내용 전체가 커밋된다.

## 📖 자세히

### 왜 필요할까
그냥 `git commit`은 index(다음 커밋에 담을 내용을 모아 둔 곳)에 있는 것을 모두 커밋한다. 같은 작업 폴더를 여러 사람이나 도구가 함께 쓰면, 남이 `git add` 해 둔 변경까지 내 커밋에 섞일 수 있다.

경로를 주면 git은 그 경로만 담은 커밋을 만든다.

```bash
git status --short              # 누가 무엇을 바꿨는지 확인
git diff HEAD -- docs/a.md      # 이 파일에 내 줄만 있는지 확인
git add docs/new.md             # 새(untracked) 파일은 먼저 add 해야 한다
git commit -m "docs: 정리" -- docs/a.md docs/new.md
```

### 주의
- 한 파일 안에 내 변경과 남의 변경이 섞여 있으면 경로 지정으로는 나눌 수 없다. 파일 전체가 들어간다.
- merge 충돌을 해결하는 중에는 이런 부분 커밋이 거부된다.

## 🔎 더 공부할 것

- git add -p - 한 파일 안의 변경을 골라 담기
- git worktree - 작업 폴더를 분리해 서로 섞이지 않게 하기

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#git` `#commit` `#staging` | 2026-12-19 | [예제 보기](../../example/node-express/git-commit-pathspec-only) |
