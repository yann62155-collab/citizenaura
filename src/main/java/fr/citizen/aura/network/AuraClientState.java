package fr.citizen.aura.network;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AuraClientState {
    public record Aura(String name, int color, String style) {}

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
            else AURAS.put(id, new Aura(payload.playerName(), payload.color() & 0xFFFFFF, payload.style()));
        } catch (IllegalArgumentException ignored) {
            // Ignore malformed identifiers rather than breaking the render loop.
        }
    }

    public static Aura get(UUID id) {
        return AURAS.get(id);
    }

    public static void clear() {
        AURAS.clear();
    }
}
