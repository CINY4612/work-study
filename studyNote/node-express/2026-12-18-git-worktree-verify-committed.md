<!-- meta (read by scripts, hidden on GitHub)
category: node-express
tags: [git, worktree, commit, verification]
date: 2026-12-18
example: example/node-express/git-worktree-verify-committed
status: auto
-->

# git worktree로 커밋된 상태만 검사하기

> [!NOTE]
> 작업 폴더에는 커밋 안 된 파일이 섞여 있어 내 커밋만으로 동작하는지 알 수 없다. git worktree로 HEAD를 새 폴더에 꺼내 검사한다.

> [!WARNING]
> **헷갈린 점** · 여럿이 한 작업 폴더를 쓰면 `git commit -- 파일`로 경로를 지정해야 남이 stage(커밋 대기)한 변경이 섞이지 않는다.

## 📖 자세히

### 왜 이렇게 동작할까
테스트나 빌드는 **작업 폴더의 파일**을 읽는다. 추적되지 않는(untracked) 파일이나 수정 중인 파일이 있으면, 내 컴퓨터에서는 통과해도 커밋만 받은 사람은 실패할 수 있다. 반대로 남이 작업 중인 코드 때문에 내 검사가 깨지기도 한다.

`git worktree`는 같은 저장소(객체 DB)를 공유하는 **작업 폴더를 하나 더** 만든다. 새 폴더에는 커밋된 내용만 있고, 원래 폴더의 변경은 건드리지 않는다. `git stash`처럼 작업 중인 파일을 치웠다가 되돌릴 필요가 없다.

```bash
git worktree add --detach ../verify HEAD   # 커밋된 상태만 새 폴더에
# ../verify 에서 빌드, 테스트
git worktree remove ../verify
```

커밋할 때도 범위를 좁힌다.

```bash
git commit -m "docs: update" -- docs/guide.md   # 이 파일의 변경만 커밋
git show --stat HEAD                            # 섞인 파일이 없는지 확인
```

주의: 경로를 지정해도 **그 파일 안의** 모든 변경이 들어간다. 같은 파일을 두 사람이 고쳤다면 `git add -p`로 나눠야 한다. 의존성 폴더처럼 추적하지 않는 것은 새 폴더에 없으므로 다시 설치해야 할 수 있다.

## 🔎 더 공부할 것

- git stash -u - untracked 파일까지 잠시 치우기
- git add -p - 한 파일 안의 변경을 골라 담기
- CI의 clean checkout - 같은 검증을 서버에서 자동으로 하는 이유

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `node-express` | `#git` `#worktree` `#commit` `#verification` | 2026-12-18 | [예제 보기](../../example/node-express/git-worktree-verify-committed) |
