package dev.workhard;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public record ClusterConfig(String serverId, Map<String, String> nodes, List<String> group) {

    public static ClusterConfig load(String resource) {
        Properties p = new Properties();
        try (InputStream in = ClusterConfig.class.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalArgumentException("설정 파일 없음: " + resource);
            }
            p.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        Map<String, String> nodes = new HashMap<>();
        for (String key : p.stringPropertyNames()) {
            if (key.startsWith("node.")) {
                nodes.put(key.substring("node.".length()), p.getProperty(key));
            }
        }
        List<String> group = Arrays.asList(p.getProperty("group").split(","));
        return new ClusterConfig(p.getProperty("server-id"), nodes, group);
    }
}
