<!-- meta (read by scripts, hidden on GitHub)
category: javascript
tags: [callback, promise, error-handling, hang]
date: 2026-12-09
example: example/node-express/callback-never-called-on-throw
status: auto
-->

# 예외가 나면 콜백이 끝내 불리지 않는다

> [!NOTE]
> 콜백을 부르기 전에 예외가 나면 그 콜백은 끝내 불리지 않습니다. 에러를 로그만 남기고 삼키면, 기다리는 쪽은 실패 응답도 없이 멈춥니다.

> [!WARNING]
> **헷갈린 점** · 설정 행이 없어 undefined의 속성을 읽거나, true|객체 값에서 .facingMode.ideal처럼 바로 파고들 때 자주 생깁니다.

## 📖 자세히

### 왜 멈추나
`setInit(cb)` 같은 함수가 비동기 작업 안에서 `cb`를 부르는 구조라고 해 봅시다. 중간에 TypeError가 나면 Promise 체인이 reject됩니다. 그런데 그 reject를 `catch`에서 로그만 남기고 끝내면 `cb`는 영원히 불리지 않습니다. 호출한 쪽은 성공 응답도 실패 응답도 보내지 못하고 멈춥니다. 화면에는 아무 변화가 없어서 '조용한 멈춤'으로 보입니다.

```ts
// 잘못된 예: rows가 비면 TypeError, cb는 안 불림
fetchSetting().then((d) => { const s = d.rows[0]; cb(s.mode); })
  .catch((e) => console.error(e));
// 올바른 예: 어떤 경로로 끝나든 cb를 한 번 부른다
fetchSetting().then((d) => cb(d.rows?.[0]?.mode ?? 'default'))
  .catch(() => cb('default'));
```
`video: true | { facingMode: ... }`처럼 타입이 둘 중 하나인 값은 `typeof v === 'object'`로 먼저 확인한 뒤에 속성을 읽어야 합니다.

## 🔎 더 공부할 것

- Promise.prototype.finally - 성공·실패 모두 정리 코드 실행
- https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Operators/Optional_chaining - 옵셔널 체이닝
- TypeScript 타입 좁히기(narrowing) - 유니언 값 안전하게 다루기

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `javascript` | `#callback` `#promise` `#error-handling` `#hang` | 2026-12-09 | [예제 보기](../../example/node-express/callback-never-called-on-throw) |
