package dev.workhard.seedconfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** 설정 파일은 저장소가 없을 때만 읽고, 이후에는 저장소 값만 쓴다. */
public class SeededConfig {

    public static String load(Path seed, Path store) throws IOException {
        if (!Files.exists(store)) {      // 첫 기동: seed를 저장소로 복사
            Files.copy(seed, store);
        }
        return Files.readString(store);  // 이후: seed 파일은 보지 않는다
    }
}
