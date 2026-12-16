package fr.citizen.aura;

import fr.citizen.aura.network.AuraNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(CitizenAura.MOD_ID)
public class CitizenAura {
    public static final String MOD_ID = "citizenaura";

    public CitizenAura(IEventBus modBus) {
        modBus.addListener(AuraNetwork::register);
        NeoForge.EVENT_BUS.addListener(AuraCommand::register);
        NeoForge.EVENT_BUS.addListener(AuraTicker::onServerTick);
    }
}
