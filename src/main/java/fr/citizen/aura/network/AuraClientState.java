package fr.citizen.aura.network;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AuraClientState {
    public record Aura(String name, int color, String style, int secondaryColor, float scale, float intensity, float speed) {}

    private static final Map<UUID, Aura> AURAS = new ConcurrentHashMap<>();

    private AuraClientState() {}

    public static void apply(AuraSyncPayload payload) {
        if (payload.clearAll()) {
            AURAS.clear();
            return;
        }
        try {
            UUID id = UUID.fromString(payload.playerId());
            if (payload.remove()) AURAS.remove(id);
            else {
                int secondary = 0xFFFFFF;
                float scale = 1.0f, intensity = 1.0f, speed = 1.0f;
                try {
                    String[] values = payload.settings().split(",");
                    if (values.length == 4) {
                        secondary = Integer.parseInt(values[0]) & 0xFFFFFF;
                        scale = clamp(Float.parseFloat(values[1]), 0.25f, 3.0f);
                        intensity = clamp(Float.parseFloat(values[2]), 0.1f, 1.5f);
                        speed = clamp(Float.parseFloat(values[3]), 0.25f, 3.0f);
                    }
                } catch (RuntimeException ignored) {
                    // Invalid visual settings fall back to safe defaults.
                }
                AURAS.put(id, new Aura(payload.playerName(), payload.color() & 0xFFFFFF,
                        payload.style(), secondary, scale, intensity, speed));
            }
        } catch (IllegalArgumentException ignored) {
            // Ignore malformed identifiers rather than breaking the render loop.
        }
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) return 1.0f;
        return Math.max(min, Math.min(max, value));
    }

    public static Aura get(UUID id) {
        return AURAS.get(id);
    }

    public static void clear() {
        AURAS.clear();
    }
}
