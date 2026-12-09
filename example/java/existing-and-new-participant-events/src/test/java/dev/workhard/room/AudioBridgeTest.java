package dev.workhard.room;

import dev.workhard.room.AudioBridge.Participant;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AudioBridgeTest {
    @Test
    void newOnlyHandlerMissesParticipantWhoWasAlreadyThere() {
        var bad = new AudioBridge(false);
        bad.onExisting(List.of(new Participant("agent", true)));
        assertNull(bad.audioFrom()); // 먼저 있던 상담사 소리를 놓침
    }

    @Test
    void handlingBothPathsConnectsExistingParticipant() {
        var ok = new AudioBridge(true);
        ok.onExisting(List.of(new Participant("agent", true)));
        assertEquals("agent", ok.audioFrom());
    }

    @Test
    void videoOnlyParticipantDoesNotOverwriteAudio() {
        var ok = new AudioBridge(true);
        ok.onNew(new Participant("agent", true));
        ok.onNew(new Participant("camera-only", false));
        assertEquals("agent", ok.audioFrom());
    }
}
