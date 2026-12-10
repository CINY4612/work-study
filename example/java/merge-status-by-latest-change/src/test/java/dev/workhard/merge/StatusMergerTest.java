package dev.workhard.merge;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.workhard.merge.StatusMerger.StatusEntry;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StatusMergerTest {

    // 사용자 kim은 node-1에서 node-2로 옮겼다. node-1에는 이전 상태가 남아 있다.
    private final Map<String, StatusEntry> node1 = Map.of(
        "kim", new StatusEntry("READY", 100),
        "lee", new StatusEntry("AWAY", 150));
    private final Map<String, StatusEntry> node2 = Map.of(
        "kim", new StatusEntry("BUSY", 200));

    @Test
    void movedUserShowsLatestStatusRegardlessOfNodeOrder() {
        assertEquals("BUSY", StatusMerger.mergeLatest(List.of(node1, node2)).get("kim").status());
        assertEquals("BUSY", StatusMerger.mergeLatest(List.of(node2, node1)).get("kim").status());
    }

    @Test
    void unreachableNodeIsJustEmpty() {
        // 상대 서버에 연결할 수 없으면 빈 Map으로 보고 자기 서버 값만 쓴다
        Map<String, StatusEntry> merged = StatusMerger.mergeLatest(List.of(node1, Map.of()));
        assertEquals("READY", merged.get("kim").status());
        assertEquals(2, merged.size());
    }

    @Test
    void listsAreMergedWithoutDuplicates() {
        List<String> merged = StatusMerger.mergeDistinct(List.of(List.of("r1", "r2"), List.of("r2", "r3")));
        assertEquals(List.of("r1", "r2", "r3"), merged);
    }
}
