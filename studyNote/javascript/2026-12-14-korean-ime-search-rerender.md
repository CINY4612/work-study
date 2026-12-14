<!-- meta (read by scripts, hidden on GitHub)
category: javascript
tags: [ime, dom, input, rendering]
date: 2026-12-14
example: example/node-express/ime-search-rerender
status: auto
-->

# 검색창을 다시 그리면 한글이 분리되는 이유

> [!NOTE]
> 한글은 IME(자모를 조합해 글자를 만드는 입력기)가 조합 중인데, 글자마다 input 요소를 새로 만들면 조합이 끊겨 자모가 분리된다.

> [!WARNING]
> **헷갈린 점** · input은 그대로 두고 결과 목록(표)만 다시 그린다. 값과 포커스를 복원해도 조합 상태는 복원할 수 없다.

## 📖 자세히

### 왜 이렇게 동작할까
'도'를 칠 때 `ㄷ`과 `ㅗ`는 같은 input 요소 안에서 조합된다. `input` 이벤트는 조합 중에도 발생하므로, 여기서 화면 전체를 `innerHTML`로 갈아끼우면 조합하던 요소가 사라진다. 영어는 조합 과정이 없어 이 문제가 잘 드러나지 않는다.

```js
// 잘못된 예: 입력칸까지 새로 만든다
input.addEventListener('input', () => {
  page.innerHTML = renderSearchBox(input.value) + renderTable(input.value);
});

// 올바른 예: 바뀌는 부분만 다시 그린다
input.addEventListener('input', () => {
  tableArea.innerHTML = renderTable(input.value);
});
```

Enter로 검색을 실행한다면 `keydown`에서 `event.isComposing`이 true일 때는 무시해야 조합 확정용 Enter가 중복 처리되지 않는다.

## 🔎 더 공부할 것

- https://developer.mozilla.org/en-US/docs/Web/API/Element/compositionstart_event - 조합 시작·끝 이벤트
- https://developer.mozilla.org/en-US/docs/Web/API/KeyboardEvent/isComposing - 조합 중 키 입력 구분
- 디바운스 - 입력할 때마다 검색하는 비용 줄이기

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `javascript` | `#ime` `#dom` `#input` `#rendering` | 2026-12-14 | [예제 보기](../../example/node-express/ime-search-rerender) |
