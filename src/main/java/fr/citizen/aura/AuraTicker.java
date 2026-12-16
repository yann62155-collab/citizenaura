package fr.citizen.aura;

import fr.citizen.aura.network.AuraSyncPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Synchronise l'état des auras vers les clients Java.
 * Le rendu est effectué côté client par AuraClientRenderer : aucune particule vanilla.
 */
public final class AuraTicker {
    private static final int SYNC_INTERVAL = 20;

    private AuraTicker() {}

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % SYNC_INTERVAL != 0) return;

        AuraData data = AuraData.get(server);
        PacketDistributor.sendToAllPlayers(AuraSyncPayload.clear());

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.isSpectator() || player.isInvisible()) continue;

            AuraData.Entry entry = data.get(player.getUUID());
            if (entry == null) entry = fr.citizen.aura.api.CitizenAuraApi.automatic(player.getUUID());
            if (entry == null) continue;
            if (!player.getGameProfile().getName().equalsIgnoreCase(entry.name())) continue;

            PacketDistributor.sendToAllPlayers(AuraSyncPayload.upsert(
                    player.getUUID(), entry.name(), entry.color(), entry.style().id(),
                    entry.secondaryColor(), entry.scale(), entry.intensity(), entry.speed()));
        }
    }
}
