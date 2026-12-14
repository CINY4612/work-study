import assert from 'node:assert/strict';
import { test } from 'node:test';
import { SearchPage } from '../src/searchPage.js';

test('검색해도 입력칸은 같은 객체이고 목록만 바뀐다', () => {
  const page = new SearchPage(['도서관 안내', '주문 내역']);
  const before = page.input;

  page.input.type('도서');

  assert.equal(page.input, before); // 다시 만들지 않아야 IME 조합이 유지된다
  assert.deepEqual(page.rows, ['도서관 안내']);
});
