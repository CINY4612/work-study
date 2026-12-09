package dev.workhard.room;

import java.util.List;

// 전화 쪽으로 보낼 음성을 방 참가자 중 하나에서 골라 연결한다
public class AudioBridge {
    public record Participant(String id, boolean hasAudio) {}

    private final boolean handleExisting;
    private String audioFrom;

    public AudioBridge(boolean handleExisting) { this.handleExisting = handleExisting; }

    // 내가 방에 들어갈 때 받는 기존 참가자 목록
    public void onExisting(List<Participant> ps) {
        if (handleExisting) ps.forEach(this::consider); // 버그 버전은 여기서 아무것도 안 한다
    }

    // 나보다 늦게 들어온 참가자
    public void onNew(Participant p) { consider(p); }

    private void consider(Participant p) {
        if (!p.hasAudio()) return; // 영상 전용(카메라만, 화면 공유)은 음성 연결을 덮어쓰지 않는다
        audioFrom = p.id();
    }

    public String audioFrom() { return audioFrom; }
}
