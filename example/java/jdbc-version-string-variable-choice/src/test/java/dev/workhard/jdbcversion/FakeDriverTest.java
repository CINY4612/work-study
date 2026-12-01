package dev.workhard.jdbcversion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.workhard.jdbcversion.FakeDriver.ServerInfo;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FakeDriverTest {

    // 이 서버는 옛 변수만 가진다
    private static final Set<String> VARS = Set.of("tx_isolation");

    @Test
    void directConnectionWithPrefixWorks() {
        var server = new ServerInfo("5.5.5-10.11.18-MariaDB", VARS);
        assertEquals("tx_isolation", FakeDriver.connect(server));
    }

    @Test
    void proxyWithoutPrefixIsMistakenForNewMysql() {
        var server = new ServerInfo("10.11.18-MariaDB", VARS);
        var e = assertThrows(IllegalStateException.class, () -> FakeDriver.connect(server));
        assertEquals("Unknown system variable 'transaction_isolation'", e.getMessage());
    }

    @Test
    void proxyWithPrefixWorksAgain() {
        var server = new ServerInfo("5.5.5-10.11.18-MariaDB", VARS);
        assertEquals("tx_isolation", FakeDriver.connect(server));
    }
}
