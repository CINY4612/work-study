<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [config, persistence, proxy, placeholder]
date: 2026-12-01
example: example/java/seed-config-first-boot-only
status: auto
-->

# 초기 설정 파일은 첫 기동에만 반영된다

> [!NOTE]
> 일부 서버는 설정 파일을 저장소(DB)가 없을 때 한 번만 읽고, 이후에는 저장소 값만 쓴다.

> [!WARNING]
> **헷갈린 점** · 그래서 자리표시자를 그대로 넣고 기동했다면 파일만 고쳐서는 안 바뀌고 저장소를 지운 뒤 다시 띄워야 한다.

## 📖 자세히

### 왜 이렇게 동작할까
실행 중에 값을 바꿀 수 있는 서버는 변경 내용을 내부 저장소에 남깁니다. 재기동할 때마다 설정 파일로 덮어쓰면 그 변경이 사라지므로, 파일은 저장소가 비어 있는 첫 기동의 초기값(seed)으로만 씁니다.

1. 저장소 파일이 없다 -> 설정 파일 값을 읽어 저장소에 복사한다.
2. 저장소 파일이 있다 -> 설정 파일은 무시하고 저장소 값을 쓴다.
3. 설정 파일을 고쳐도 2번 상태에서는 반영되지 않는다.
4. 반영하려면 저장소를 지우고 다시 기동하거나, 실행 중에 관리 명령으로 값을 바꾼다.

```java
static String load(Path seed, Path store) throws IOException {
    if (!Files.exists(store)) {              // 첫 기동에만 seed를 복사
        Files.copy(seed, store);
    }
    return Files.readString(store);          // 이후에는 항상 저장소 값
}
```

### 주의점
- `<PASSWORD>` 같은 자리표시자를 복붙한 채 첫 기동하면 그 문자열이 그대로 비밀번호가 된다.
- 기동 전에 `grep`으로 `<...>` 형태가 남아 있는지 확인한다.
- 저장소를 지우면 실행 중에 바꾼 설정도 함께 사라진다.

## 🔎 더 공부할 것

- 설정 우선순위 - 파일, 환경변수, 저장소 중 무엇이 이기는지
- 관리 인터페이스로 런타임 변경 - 재기동 없이 바꾸는 방식
- 시크릿 주입 - 자리표시자 복붙 사고 막기

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#config` `#persistence` `#proxy` `#placeholder` | 2026-12-01 | [예제 보기](../../example/java/seed-config-first-boot-only) |
