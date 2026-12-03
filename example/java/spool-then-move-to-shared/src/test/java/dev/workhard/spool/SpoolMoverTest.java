package dev.workhard.spool;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SpoolMoverTest {
    @TempDir
    Path root;

    private Path dir(String name) throws IOException {
        return Files.createDirectories(root.resolve(name));
    }

    /** 디렉터리 자리에 일반 파일을 두어 '저장소 장애'를 흉내 낸다 */
    private Path broken(String name) throws IOException {
        return Files.writeString(root.resolve(name), "not a directory");
    }

    @Test
    void finishedFileMovesToSharedAndLeavesSpool() throws IOException {
        Path spool = dir("spool");
        SpoolMover mover = new SpoolMover(spool, dir("shared"), dir("backup"));
        Files.writeString(spool.resolve("a.webm"), "data");

        Path at = mover.finished("a.webm");

        assertEquals(root.resolve("shared").resolve("a.webm"), at);
        assertFalse(Files.exists(spool.resolve("a.webm")));
    }

    @Test
    void sharedDownGoesToBackupAndIsStillFound() throws IOException {
        Path spool = dir("spool");
        SpoolMover mover = new SpoolMover(spool, broken("shared"), dir("backup"));
        Files.writeString(spool.resolve("a.webm"), "data");

        mover.finished("a.webm");

        assertEquals(Optional.of(root.resolve("backup").resolve("a.webm")), mover.find("a.webm"));
    }

    @Test
    void originalStaysWhenEveryTargetFails() throws IOException {
        Path spool = dir("spool");
        SpoolMover mover = new SpoolMover(spool, broken("shared"), broken("backup"));
        Files.writeString(spool.resolve("a.webm"), "data");

        assertThrows(IOException.class, () -> mover.finished("a.webm"));
        // 옮기지 못했어도 원본은 남아 있고, 임시 폴더에서 찾을 수 있다
        assertEquals(Optional.of(spool.resolve("a.webm")), mover.find("a.webm"));
    }

    @Test
    void sweepSkipsFilesStillInProgress() throws IOException {
        Path spool = dir("spool");
        SpoolMover mover = new SpoolMover(spool, dir("shared"), dir("backup"));
        Files.writeString(spool.resolve("done.webm"), "data");
        Files.writeString(spool.resolve("recording.webm"), "data");
        mover.started("recording.webm");

        assertEquals(1, mover.sweep());
        assertTrue(Files.exists(spool.resolve("recording.webm"))); // 쓰는 중인 파일은 그대로
        assertTrue(Files.exists(root.resolve("shared").resolve("done.webm")));
    }
}
