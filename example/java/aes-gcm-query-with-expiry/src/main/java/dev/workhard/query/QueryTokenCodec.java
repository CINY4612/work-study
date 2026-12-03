package dev.workhard.query;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.nio.ByteBuffer;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;

import static java.nio.charset.StandardCharsets.UTF_8;

/** 주소 쿼리에 실어 보낼 값을 AES-GCM으로 암호화한다. 모든 서버가 같은 키를 쓴다 */
public class QueryTokenCodec {
    private static final int IV_BYTES = 12;   // GCM 권장 IV 길이
    private static final int TAG_BITS = 128;  // 인증 태그 길이

    private final SecretKey key;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public QueryTokenCodec(SecretKey key, Clock clock) {
        this.key = key;
        this.clock = clock;
    }

    public String encode(String userId, String payload, Duration ttl) {
        long expiresAt = clock.instant().plus(ttl).getEpochSecond();
        String plain = userId + "\n" + expiresAt + "\n" + payload; // 사용자와 만료를 함께 암호화
        byte[] iv = new byte[IV_BYTES];
        random.nextBytes(iv); // 매번 새 IV
        try {
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, iv));
            byte[] ct = cipher.doFinal(plain.getBytes(UTF_8)); // 끝에 태그가 붙어 나온다
            byte[] out = ByteBuffer.allocate(iv.length + ct.length).put(iv).put(ct).array();
            return Base64.getUrlEncoder().withoutPadding().encodeToString(out);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** 변조, 다른 사용자, 만료 중 하나라도 해당하면 empty */
    public Optional<String> decode(String token, String currentUserId) {
        try {
            byte[] all = Base64.getUrlDecoder().decode(token);
            if (all.length <= IV_BYTES) return Optional.empty();
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(TAG_BITS, all, 0, IV_BYTES));
            // 태그가 맞지 않으면 AEADBadTagException (GeneralSecurityException 하위)
            byte[] plain = cipher.doFinal(all, IV_BYTES, all.length - IV_BYTES);
            String[] parts = new String(plain, UTF_8).split("\n", 3);
            if (parts.length != 3 || !parts[0].equals(currentUserId)) return Optional.empty();
            if (clock.instant().getEpochSecond() > Long.parseLong(parts[1])) return Optional.empty();
            return Optional.of(parts[2]);
        } catch (IllegalArgumentException | GeneralSecurityException e) {
            return Optional.empty(); // 잘못된 Base64, 숫자 형식, 태그 불일치, 다른 키
        }
    }
}
