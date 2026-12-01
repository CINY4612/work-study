package dev.workhard.seedconfig;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SeededConfigTest {

    @TempDir
    Path dir;

    @Test
    void firstBootCopiesSeed() throws IOException {
        Path seed = dir.resolve("seed.txt");
        Files.writeString(seed, "<ADMIN_PW>");
        // 자리표시자가 그대로 값이 된다
        assertEquals("<ADMIN_PW>", SeededConfig.load(seed, dir.resolve("store.db")));
    }

    @Test
    void editingSeedAfterFirstBootHasNoEffect() throws IOException {
        Path seed = dir.resolve("seed.txt");
        Path store = dir.resolve("store.db");
        Files.writeString(seed, "<ADMIN_PW>");
        SeededConfig.load(seed, store);

        Files.writeString(seed, "real-secret");
        assertEquals("<ADMIN_PW>", SeededConfig.load(seed, store)); // 안 바뀐다
    }

    @Test
    void deletingStoreAppliesNewSeed() throws IOException {
        Path seed = dir.resolve("seed.txt");
        Path store = dir.resolve("store.db");
        Files.writeString(seed, "<ADMIN_PW>");
        SeededConfig.load(seed, store);

        Files.writeString(seed, "real-secret");
        Files.delete(store);                                          // 저장소 삭제
        assertEquals("real-secret", SeededConfig.load(seed, store));  // 다시 seed 반영
    }
}
