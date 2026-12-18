<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [cache, invalidation, build, troubleshooting]
date: 2026-12-18
example: example/java/stale-build-cache-invalidation
status: auto
-->

# 소스는 멀쩡한데 캐시 때문에 나는 오류

> [!NOTE]
> 도구의 캐시는 수정 시각이나 내용 해시가 같으면 다시 분석하지 않는다. 잘못 저장된 결과는 소스가 그대로인 한 계속 쓰인다.

> [!WARNING]
> **헷갈린 점** · 존재하는 타입을 못 찾는다는 오류가 나면 코드를 고치기 전에 깨끗한 복사본이나 캐시 재생성으로 확인한다.

## 📖 자세히

### 왜 이렇게 동작할까
에디터와 빌드 도구는 매번 전체를 분석하지 않고, 파일별 분석 결과를 저장해 둔다. 다시 분석할지는 **캐시 키**로 정한다.

| 캐시 키 | 놓치는 경우 |
|---|---|
| 수정 시각(mtime) | 내용이 바뀌었는데 시각이 같거나 되돌려진 경우 |
| 내용 해시 | 내용 변화는 잡지만, 처음에 잘못 저장한 결과는 그대로 남는다 |

두 번째가 중요하다. 분석 도중에 문제가 생겨 빈 결과가 저장되면, 입력이 같으므로 도구는 그 결과가 맞다고 본다. 이때는 **캐시를 지워 다시 만들게** 해야 한다.

```java
Entry<V> cached = entries.get(file);
// 키가 같으면 loader를 부르지 않는다. 저장된 값이 틀려도 알 수 없다
if (cached != null && cached.stamp().equals(stamp)) return cached.value();
```

확인 순서:
1. 새로 받은 복사본에서 같은 오류가 나는지 본다. 안 나면 코드가 아니라 로컬 상태 문제다.
2. 도구를 끄고 **자동 생성되는** 캐시 폴더만 지운다.
3. 반복되면 같은 폴더를 두 프로세스가 동시에 쓰는지 확인한다.

## 🔎 더 공부할 것

- Gradle incremental build - 입력과 출력의 해시로 작업을 건너뛰는 방식
- Gradle --rerun-tasks - 캐시 판단을 무시하고 다시 실행하기
- IDE의 Invalidate Caches - 인덱스를 새로 만드는 기능

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#cache` `#invalidation` `#build` `#troubleshooting` | 2026-12-18 | [예제 보기](../../example/java/stale-build-cache-invalidation) |
