package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class ClusterConfigTest {

    @Test
    void bindsExactValuesFromTestFixture() {
        ClusterConfig config = ClusterConfig.load("/cluster-binding-test.properties");

        assertEquals("a", config.serverId());
        assertEquals("http://b.example.test", config.nodes().get("b"));
        assertEquals(List.of("a", "b"), config.group());
    }

    @Test
    void realConfigKeepsInvariants() {
        ClusterConfig config = ClusterConfig.load("/cluster.properties");

        // 노드 수나 주소는 고정하지 않고 관계만 확인한다
        assertTrue(config.nodes().containsKey(config.serverId()));
        assertTrue(config.nodes().keySet().containsAll(config.group()));
        assertTrue(config.nodes().values().stream().noneMatch(String::isBlank));
    }
}
