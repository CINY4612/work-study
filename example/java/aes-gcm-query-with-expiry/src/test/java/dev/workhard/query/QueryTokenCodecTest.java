package dev.workhard.query;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class QueryTokenCodecTest {
    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");
    private SecretKey sharedKey;

    @BeforeEach
    void setUp() throws Exception {
        KeyGenerator gen = KeyGenerator.getInstance("AES");
        gen.init(256);
        sharedKey = gen.generateKey();
    }

    private QueryTokenCodec server(SecretKey key, Instant now) {
        return new QueryTokenCodec(key, Clock.fixed(now, ZoneOffset.UTC));
    }

    @Test
    void otherServerWithSameKeyCanRead() {
        String token = server(sharedKey, NOW).encode("user-1", "order=42", Duration.ofSeconds(30));
        // 5초 뒤 다른 서버(같은 키)가 읽는다
        assertEquals(Optional.of("order=42"),
                server(sharedKey, NOW.plusSeconds(5)).decode(token, "user-1"));
    }

    @Test
    void tamperedTokenIsRejected() {
        String token = server(sharedKey, NOW).encode("user-1", "order=42", Duration.ofSeconds(30));
        byte[] bytes = Base64.getUrlDecoder().decode(token);
        bytes[bytes.length / 2] ^= 1; // 한 비트만 바꾼다
        String tampered = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        assertEquals(Optional.empty(), server(sharedKey, NOW).decode(tampered, "user-1"));
    }

    @Test
    void expiredOrOtherUserIsRejected() {
        String token = server(sharedKey, NOW).encode("user-1", "order=42", Duration.ofSeconds(30));

        assertEquals(Optional.empty(), server(sharedKey, NOW.plusSeconds(31)).decode(token, "user-1"));
        assertEquals(Optional.empty(), server(sharedKey, NOW).decode(token, "user-2"));
    }

    @Test
    void serverWithDifferentKeyCannotRead() throws Exception {
        String token = server(sharedKey, NOW).encode("user-1", "order=42", Duration.ofSeconds(30));
        KeyGenerator gen = KeyGenerator.getInstance("AES");
        gen.init(256);

        // 서버마다 키가 다르면 이동한 서버에서 값을 읽지 못한다
        assertEquals(Optional.empty(), server(gen.generateKey(), NOW).decode(token, "user-1"));
    }
}
