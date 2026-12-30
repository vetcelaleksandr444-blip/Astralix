package ru.astral.looks.data;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class PlayerChakraData {
    public static class State {
        public int tails = 0;
        public boolean cloakActive = false;
        public boolean sageEyeActive = false;
        public int rasenganPhase = 0; // 0=none, 1=cast, 2=dash
        public int rasenganTicks = 0;
        public int visualEffectType = 0; // 0=none, 4=beam, 9=wave
        public int visualEffectTicks = 0;
        public double fxX, fxY, fxZ, dirX, dirY, dirZ;
    }

    private static final Map<UUID, State> STATES = new WeakHashMap<>();

    public static State get(UUID id) {
        return STATES.computeIfAbsent(id, k -> new State());
    }
}
