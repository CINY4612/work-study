package dev.workhard.migration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class ColumnMigratorTest {

    private static final List<String> SCHEMAS = List.of("tenant_a", "tenant_b", "tenant_c");

    @Autowired JdbcTemplate jdbc;
    @Autowired ColumnMigrator migrator;

    @BeforeEach
    void setUp() {
        for (String s : SCHEMAS) {
            jdbc.execute("DROP SCHEMA IF EXISTS " + s + " CASCADE");
            jdbc.execute("CREATE SCHEMA " + s);
        }
        // a: 컬럼 없음, b: 이미 컬럼 있음, c: 테이블 자체가 없음
        jdbc.execute("CREATE TABLE tenant_a.order_history (id INT PRIMARY KEY)");
        jdbc.execute("CREATE TABLE tenant_b.order_history (id INT PRIMARY KEY, server_id VARCHAR(10))");
        jdbc.update("INSERT INTO tenant_a.order_history (id) VALUES (1)");
    }

    @Test
    void addsOnlyWhereNeededAndReportsEachSchema() {
        Map<String, String> r = migrator.addColumn(SCHEMAS, "order_history", "server_id", "VARCHAR(10)");

        assertEquals("ADDED", r.get("tenant_a"));
        assertEquals("SKIP: column exists", r.get("tenant_b"));
        assertEquals("SKIP: no table", r.get("tenant_c"));
    }

    @Test
    void runningTwiceIsSafe() {
        migrator.addColumn(SCHEMAS, "order_history", "server_id", "VARCHAR(10)");
        // 두 번째 실행: Duplicate column 오류 없이 전부 SKIP
        Map<String, String> second = migrator.addColumn(SCHEMAS, "order_history", "server_id", "VARCHAR(10)");

        assertEquals("SKIP: column exists", second.get("tenant_a"));
    }

    @Test
    void existingRowsStayNullWhenColumnIsNullable() {
        migrator.addColumn(SCHEMAS, "order_history", "server_id", "VARCHAR(10)");

        String v = jdbc.queryForObject("SELECT server_id FROM tenant_a.order_history WHERE id = 1", String.class);
        assertNull(v); // 기존 행은 기본값이 아니라 NULL
    }

    @Test
    void insertingBeforeColumnExistsFails() {
        // 앱이 DB보다 먼저 배포되면 이런 오류가 난다 (DB 먼저, 앱 나중)
        assertThrows(BadSqlGrammarException.class,
            () -> jdbc.update("INSERT INTO tenant_a.order_history (id, server_id) VALUES (2, '1')"));
    }

    @Test
    void rejectsUnsafeIdentifier() {
        assertThrows(IllegalArgumentException.class,
            () -> migrator.addColumn(List.of("tenant_a; DROP TABLE x"), "order_history", "server_id", "VARCHAR(10)"));
    }
}
