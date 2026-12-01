package dev.workhard.delegatedpool;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class GatewayTest {

    @Test
    void usesLocalPortFirst() {
        var a = new Gateway(List.of(1000));
        var b = new Gateway(List.of(2000));
        a.setPeer(b);

        assertEquals(1000, a.allocate("room-1").getAsInt());
        assertEquals(1, b.freeCount()); // 상대 풀은 그대로
    }

    @Test
    void delegatesToPeerWhenLocalPoolIsEmpty() {
        var a = new Gateway(List.of());
        var b = new Gateway(List.of(2000));
        a.setPeer(b);

        assertEquals(2000, a.allocate("room-1").getAsInt());
        assertEquals(0, b.freeCount());
    }

    @Test
    void releaseGoesBackToTheLendingPool() {
        var a = new Gateway(List.of());
        var b = new Gateway(List.of(2000));
        a.setPeer(b);

        a.allocate("room-1");
        a.release("room-1"); // 호출자는 내 쪽으로만 반납

        assertEquals(1, b.freeCount()); // 실제로는 빌려준 풀로 복귀
        assertEquals(0, a.freeCount()); // 내 풀에 남의 포트가 섞이지 않는다
        assertTrue(a.allocate("room-2").isPresent());
    }
}
