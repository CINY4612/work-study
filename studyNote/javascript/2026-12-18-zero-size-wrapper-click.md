<!-- meta (read by scripts, hidden on GitHub)
category: javascript
tags: [e2e, dom, selector, css]
date: 2026-12-18
example: example/node-express/zero-size-wrapper-click
status: auto
-->

# 크기 0×0인 래퍼는 클릭되지 않는다

> [!NOTE]
> E2E 도구는 크기가 0인 요소를 안 보이는 것으로 판단한다. 감싼 껍데기가 아니라 실제 버튼을 선택해야 한다.

> [!WARNING]
> **헷갈린 점** · 화면에 버튼이 보여도 선택자가 가리키는 부모는 0×0일 수 있다. 자식이 absolute면 부모 크기에 안 잡힌다.

## 📖 자세히

### 왜 이렇게 동작할까
`position: absolute`나 `fixed`인 자식은 일반 배치 흐름에서 빠진다. 그래서 다른 내용이 없는 부모는 높이나 너비가 0이 될 수 있다. 자식은 화면에 그려지지만 부모에는 누를 영역이 없다.

```ts
// 브라우저 콘솔에서 선택자가 가리키는 요소의 크기를 확인한다
const box = document.querySelector("#order-area")!.getBoundingClientRect();
console.log(box.width, box.height); // 0 0 이면 클릭 대상이 잘못됐다
```

- 잘못된 예: 영역 이름(`#order-area`)을 클릭
- 올바른 예: 사용자가 실제로 누르는 버튼(역할과 글자)을 클릭

녹화 도구로 만든 선택자도 이 점을 확인한다.

## 🔎 더 공부할 것

- Element.getBoundingClientRect - 요소의 실제 크기와 위치를 확인한다
- https://developer.mozilla.org/en-US/docs/Web/CSS/position - absolute가 배치 흐름에서 빠지는 이유
- 역할 기반 선택자 - 화면 구조가 바뀌어도 덜 깨진다

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `javascript` | `#e2e` `#dom` `#selector` `#css` | 2026-12-18 | [예제 보기](../../example/node-express/zero-size-wrapper-click) |
