package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ColumnRowsTest {

    @Test
    void upperCaseLookupFindsLowerCaseColumn() {
        Map<String, Object> row = ColumnRows.caseInsensitive(Map.of("server_id", 1));
        assertEquals(1, row.get("SERVER_ID"));
    }

    @Test
    void containsKeyIgnoresCaseToo() {
        Map<String, Object> row = ColumnRows.caseInsensitive(Map.of("Order_No", "A-1"));
        assertTrue(row.containsKey("ORDER_NO"));
        assertFalse(row.containsKey("ORDER_NAME"));
    }

    @Test
    void missingColumnStillReturnsNull() {
        Map<String, Object> row = ColumnRows.caseInsensitive(Map.of("a", 1));
        assertNull(row.get("B"));
    }
}
