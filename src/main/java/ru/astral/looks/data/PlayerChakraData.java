package ru.astral.looks.data;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

public class PlayerChakraData {
    public static class State {
        public int tails = 0;
        public boolean cloakActive = false;
        public boolean sageEyeActive = false;
        public int rasenganPhase = 0;
        public int rasenganTicks = 0;
        public int visualEffectType = 0;
        public int visualEffectTicks = 0;
        public double fxX, fxY, fxZ;

        public void copyFrom(State other) {
            this.tails = other.tails;
            this.cloakActive = other.cloakActive;
            this.sageEyeActive = other.sageEyeActive;
            this.rasenganPhase = other.rasenganPhase;
            this.rasenganTicks = other.rasenganTicks;
            this.visualEffectType = other.visualEffectType;
            this.visualEffectTicks = other.visualEffectTicks;
            this.fxX = other.fxX;
            this.fxY = other.fxY;
            this.fxZ = other.fxZ;
        }
    }

    private static final Map<UUID, State> STATES = new WeakHashMap<>();

    public static State get(UUID id) {
        return STATES.computeIfAbsent(id, k -> new State());
    }
}
