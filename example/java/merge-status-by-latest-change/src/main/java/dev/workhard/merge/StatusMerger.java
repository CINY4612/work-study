package dev.workhard.merge;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 서버마다 따로 저장된 상태/목록을 하나로 합친다. */
public final class StatusMerger {

    /** 상태 값과 그 값이 바뀐 시각. 시각을 같이 저장해야 나중에 어느 쪽이 최신인지 안다. */
    public record StatusEntry(String status, long changedAtMillis) {}

    private StatusMerger() {}

    /** 같은 사용자가 여러 서버에 있으면 변경 시각이 가장 최근인 값을 고른다 (last-write-wins). */
    public static Map<String, StatusEntry> mergeLatest(List<Map<String, StatusEntry>> perNode) {
        Map<String, StatusEntry> merged = new HashMap<>();
        for (Map<String, StatusEntry> node : perNode) {
            node.forEach((userId, entry) ->
                merged.merge(userId, entry, (a, b) -> b.changedAtMillis() > a.changedAtMillis() ? b : a));
        }
        return merged;
    }

    /** 목록은 먼저 나온 순서를 지키면서 같은 ID를 한 번만 넣는다. */
    public static List<String> mergeDistinct(List<List<String>> perNode) {
        Set<String> seen = new LinkedHashSet<>();
        perNode.forEach(seen::addAll);
        return new ArrayList<>(seen);
    }
}
