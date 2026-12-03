package dev.workhard.spool;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

import static java.nio.file.StandardCopyOption.REPLACE_EXISTING;

/** 로컬 임시 폴더(spool)에 쓴 파일을 작업이 끝난 뒤 공유 저장소로 옮긴다 */
public class SpoolMover {
    private final Path spool;   // 자기 디스크: 작업 중
    private final Path shared;  // 공유 저장소(NAS): 최종 위치
    private final Path backup;  // 자기 디스크: 공유 저장소 실패 시
    private final Set<String> inProgress = ConcurrentHashMap.newKeySet();

    public SpoolMover(Path spool, Path shared, Path backup) {
        this.spool = spool;
        this.shared = shared;
        this.backup = backup;
    }

    public void started(String name) {
        inProgress.add(name);
    }

    /** 작업 완료 알림. 옮긴 위치를 돌려준다 */
    public Path finished(String name) throws IOException {
        inProgress.remove(name);
        return moveOut(name);
    }

    /** 기동 시나 주기적으로 호출: 남아 있는 파일을 옮긴다 (작업 중인 파일은 제외) */
    public int sweep() throws IOException {
        List<Path> files;
        try (Stream<Path> s = Files.list(spool)) {
            files = s.toList();
        }
        int moved = 0;
        for (Path f : files) {
            String name = f.getFileName().toString();
            if (inProgress.contains(name)) continue;
            moveOut(name);
            moved++;
        }
        return moved;
    }

    /** 최종 -> 백업 -> 임시 순으로 찾는다 */
    public Optional<Path> find(String name) {
        for (Path dir : List.of(shared, backup, spool)) {
            Path p = dir.resolve(name);
            if (Files.isRegularFile(p)) return Optional.of(p);
        }
        return Optional.empty();
    }

    private Path moveOut(String name) throws IOException {
        Path src = spool.resolve(name);
        try {
            return moveSafely(src, shared.resolve(name));
        } catch (IOException sharedFailed) {
            return moveSafely(src, backup.resolve(name)); // 이것도 실패하면 예외, 원본은 남는다
        }
    }

    private static Path moveSafely(Path src, Path dst) throws IOException {
        Path part = dst.resolveSibling(dst.getFileName() + ".part");
        Files.copy(src, part, REPLACE_EXISTING); // 실패하면 여기서 끝, 원본은 그대로
        Files.move(part, dst, REPLACE_EXISTING); // 다 복사된 뒤에만 정식 이름으로
        Files.delete(src);                       // 마지막에 원본 삭제
        return dst;
    }
}
