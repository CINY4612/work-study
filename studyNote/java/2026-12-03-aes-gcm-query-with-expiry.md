<!-- meta (read by scripts, hidden on GitHub)
category: java
tags: [aes-gcm, encryption, query-string, security]
date: 2026-12-03
example: example/java/aes-gcm-query-with-expiry
status: auto
-->

# 주소로 넘기는 값은 AES-GCM과 만료로 보호

> [!NOTE]
> 서버를 옮기며 업무 값을 쿼리로 넘길 때는 서버에서 AES-GCM으로 암호화하고, 사용자 ID와 만료 시각을 함께 넣는다.

> [!WARNING]
> **헷갈린 점** · GCM은 암호화와 변조 검사(인증 태그)를 같이 한다. 받는 서버도 복호화해야 하므로 모든 서버의 키가 같아야 한다.

## 📖 자세히

### 왜 이렇게 하나

주소의 쿼리는 서버 접근 로그, 브라우저 방문 기록, 복사한 링크에 남는다. 그래서 다음 세 가지를 막아야 한다.

1. **내용 노출:** 암호화한다. 키는 서버에만 둔다. 브라우저에서 암호화하면 키가 JS에 노출된다.
2. **변조:** **AES-GCM**(인증 암호화)은 암호문과 함께 **인증 태그**를 만든다. 한 바이트만 바꿔도 복호화 단계에서 `AEADBadTagException`이 난다. 그래서 별도 HMAC이 필요 없다.
3. **재사용:** 평문 안에 사용자 ID와 만료 시각을 넣는다. 다른 사람이 열거나 시간이 지나면 거절한다.

```java
byte[] iv = new byte[12];
random.nextBytes(iv);                       // 매번 새 IV. 같은 키로 IV를 재사용하면 GCM이 깨진다
Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
c.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
byte[] ct = c.doFinal((userId + "\n" + expiresAt + "\n" + payload).getBytes(UTF_8));
// iv + 암호문(태그 포함)을 URL-safe Base64로. '+', '/'는 쿼리에서 깨지기 쉽다
String token = Base64.getUrlEncoder().withoutPadding().encodeToString(concat(iv, ct));
```

받는 쪽은 **태그 검증 -> 사용자 확인 -> 만료 확인** 순서로 하나라도 실패하면 값을 쓰지 않는다. 읽은 뒤에는 `history.replaceState`로 주소창에서 지워 새로고침으로 다시 실행되지 않게 한다.

## 🔎 더 공부할 것

- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/javax/crypto/spec/GCMParameterSpec.html - IV와 태그 길이
- AAD(updateAAD) - 암호화하지 않고 무결성만 묶을 값
- 키 교체(key rotation) - 키 ID를 토큰 앞에 붙이는 방식

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `java` | `#aes-gcm` `#encryption` `#query-string` `#security` | 2026-12-03 | [예제 보기](../../example/java/aes-gcm-query-with-expiry) |
