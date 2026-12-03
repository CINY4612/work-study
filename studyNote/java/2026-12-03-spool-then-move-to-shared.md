<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [file, nio, shared-storage, fault-tolerance]
date: 2026-12-03
example: example/java/spool-then-move-to-shared
status: auto
-->

# 로컬에 먼저 쓰고 끝나면 공유 저장소로 옮기기

> [!NOTE]
> 쓰는 동안 공유 저장소(NAS)가 느려지면 진행 중인 작업까지 멈춘다. 그래서 자기 디스크의 임시 폴더에 먼저 쓰고, 끝난 뒤에 옮긴다.

> [!WARNING]
> **헷갈린 점** · 원본은 복사가 성공한 뒤에만 지운다. 아직 옮기지 못한 파일도 찾을 수 있게 조회는 최종 -> 백업 -> 임시 순으로 한다.

## 📖 자세히

### 왜 이렇게 하나

네트워크 저장소에 바로 쓰면 저장소가 멈출 때 쓰기 호출이 블록되고, 녹화나 업로드 같은 진행 중 작업이 같이 멈춘다. 로컬 임시 폴더(**spool**: 나중에 처리할 데이터를 잠시 쌓아 두는 곳)에 쓰면 진행 중인 작업은 로컬 디스크에만 의존한다.

1. 작업 중에는 임시 폴더에만 쓴다.
2. 완료 알림을 받으면 공유 저장소로 **복사 -> 이름 변경 -> 원본 삭제** 순으로 옮긴다. 원본 삭제를 맨 뒤에 두면 중간에 실패해도 원본이 남는다.
3. 공유 저장소가 실패하면 자기 디스크의 백업 폴더로 옮긴다.
4. 알림을 놓쳤거나 기동 중이었던 경우를 위해 기동할 때와 주기적으로 임시 폴더를 훑는다. 이때 **아직 쓰고 있는 파일은 건너뛴다.**

```java
private static Path moveSafely(Path src, Path dst) throws IOException {
    Path part = dst.resolveSibling(dst.getFileName() + ".part");
    Files.copy(src, part, REPLACE_EXISTING); // 실패하면 여기서 예외, 원본은 그대로
    Files.move(part, dst, REPLACE_EXISTING); // 다 복사된 뒤에만 정식 이름으로
    Files.delete(src);                       // 마지막에 원본 삭제
    return dst;
}
```

임시와 백업 폴더는 그 서버에만 있다. 따라서 아직 옮기지 못한 파일은 **그 서버에서만** 조회된다.

## 🔎 더 공부할 것

- Files.move와 ATOMIC_MOVE - 같은 파일 시스템일 때만 원자적이다
- 임시 파일에 쓰고 rename하는 원자적 저장 - 반쯤 쓴 파일을 노출하지 않는 방법
- WatchService - 폴더 변경 감지와 완료 알림 방식의 차이

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#file` `#nio` `#shared-storage` `#fault-tolerance` | 2026-12-03 | [예제 보기](../../example/java/spool-then-move-to-shared) |
