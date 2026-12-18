package dev.workhard;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileCacheTest {

    @TempDir
    Path dir;

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Test
    void modifiedTimeKeyMissesChangeWhenTimeIsSame() throws IOException {
        Path file = Files.writeString(dir.resolve("Book.txt"), "v1");
        FileTime fixed = FileTime.fromMillis(1_000_000);
        Files.setLastModifiedTime(file, fixed);
        FileCache<String> byTime = new FileCache<>(FileCache::modifiedTime, FileCacheTest::read);
        FileCache<String> byHash = new FileCache<>(FileCache::contentHash, FileCacheTest::read);
        byTime.get(file);
        byHash.get(file);

        Files.writeString(file, "v2");
        Files.setLastModifiedTime(file, fixed); // 시각을 되돌린다

        assertEquals("v1", byTime.get(file));
        assertEquals("v2", byHash.get(file));
    }

    @Test
    void badResultStaysUntilCacheIsCleared() throws IOException {
        Path file = Files.writeString(dir.resolve("Order.txt"), "Order");
        AtomicInteger calls = new AtomicInteger();
        // 첫 분석만 실패해 빈 값을 돌려준다고 가정
        FileCache<String> cache = new FileCache<>(
                FileCache::contentHash,
                path -> calls.getAndIncrement() == 0 ? "" : read(path));

        assertEquals("", cache.get(file));
        assertEquals("", cache.get(file)); // 내용이 같아 다시 분석하지 않는다

        cache.clear();
        assertEquals("Order", cache.get(file));
    }
}
