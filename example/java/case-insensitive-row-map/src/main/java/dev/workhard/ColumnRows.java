package dev.workhard;

import java.util.Map;
import java.util.TreeMap;

public final class ColumnRows {

    private ColumnRows() {
    }

    /** 대소문자를 구분하지 않는 행 Map으로 감싼다. 경계에서 한 번만 호출한다. */
    public static Map<String, Object> caseInsensitive(Map<String, Object> raw) {
        Map<String, Object> row = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        row.putAll(raw); // TreeMap은 비교자로 키를 비교하므로 get/containsKey도 일관된다
        return row;
    }
}
