package fr.citizen.aura.client;

import fr.citizen.aura.network.AuraClientState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;

/**
 * Évite de conserver les auras de l'ancien serveur après une déconnexion.
 */
@EventBusSubscriber(modid = "citizenaura", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class AuraClientLifecycle {
    private AuraClientLifecycle() {}

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        AuraClientState.clear();
    }
}
