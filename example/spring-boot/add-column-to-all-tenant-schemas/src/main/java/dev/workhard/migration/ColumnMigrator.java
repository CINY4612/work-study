package dev.workhard.migration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class ColumnMigrator {

    private static final String TABLE_SQL =
        "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
    private static final String COLUMN_SQL =
        "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ? AND COLUMN_NAME = ?";

    private final JdbcTemplate jdbc;

    public ColumnMigrator(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** 스키마별 결과(ADDED / SKIP: ...)를 돌려준다. 여러 번 실행해도 안전하다. */
    public Map<String, String> addColumn(List<String> schemas, String table, String column, String type) {
        requireIdentifier(table);
        requireIdentifier(column);
        requireIdentifier(type.replace("(", "_").replace(")", "")); // VARCHAR(10) 같은 타입 허용
        Map<String, String> result = new LinkedHashMap<>();
        for (String schema : schemas) {
            requireIdentifier(schema); // DDL 식별자는 ?로 바인딩할 수 없으므로 검증
            // H2는 따옴표 없는 이름을 대문자로 저장한다 (DB마다 다름)
            String s = schema.toUpperCase(Locale.ROOT);
            String t = table.toUpperCase(Locale.ROOT);
            String c = column.toUpperCase(Locale.ROOT);
            if (count(TABLE_SQL, s, t) == 0) {
                result.put(schema, "SKIP: no table");
            } else if (count(COLUMN_SQL, s, t, c) > 0) {
                result.put(schema, "SKIP: column exists");
            } else {
                jdbc.execute("ALTER TABLE " + schema + "." + table + " ADD COLUMN " + column + " " + type + " NULL");
                result.put(schema, "ADDED");
            }
        }
        return result;
    }

    private int count(String sql, Object... args) {
        Integer n = jdbc.queryForObject(sql, Integer.class, args);
        return n == null ? 0 : n;
    }

    private static void requireIdentifier(String s) {
        if (!s.matches("[A-Za-z_][A-Za-z0-9_]*")) {
            throw new IllegalArgumentException("invalid identifier: " + s);
        }
    }
}
