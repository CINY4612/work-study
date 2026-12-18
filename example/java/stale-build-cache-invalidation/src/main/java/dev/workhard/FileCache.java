package dev.workhard;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;
import java.util.function.Function;

public final class FileCache<V> {
    private record Entry<V>(String stamp, V value) {}

    private final Map<Path, Entry<V>> entries = new HashMap<>();
    private final Function<Path, String> stampOf; // 캐시 키를 만드는 방법
    private final Function<Path, V> loader;       // 비싼 분석 작업

    public FileCache(Function<Path, String> stampOf, Function<Path, V> loader) {
        this.stampOf = stampOf;
        this.loader = loader;
    }

    public V get(Path file) {
        String stamp = stampOf.apply(file);
        Entry<V> cached = entries.get(file);
        if (cached != null && cached.stamp().equals(stamp)) return cached.value();

        V value = loader.apply(file);
        entries.put(file, new Entry<>(stamp, value));
        return value;
    }

    public void clear() {
        entries.clear();
    }

    public static String modifiedTime(Path file) {
        try {
            return Files.getLastModifiedTime(file).toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static String contentHash(Path file) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(Files.readAllBytes(file)));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
