package fr.citizen.aura;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Citizen Aura : un admin donne une aura de couleur à un joueur.
 * Joueurs PC avec ParticleStorm + Ars Nouveau (et ce mod) : effets lumineux au format Bedrock.
 * Les autres (console via Geyser, PC sans ces mods) voient les particules vanilla.
 */
@Mod(CitizenAura.MOD_ID)
public class CitizenAura {
    public static final String MOD_ID = "citizenaura";

    public CitizenAura(IEventBus modBus) {
        NeoForge.EVENT_BUS.addListener(AuraCommand::register);
        NeoForge.EVENT_BUS.addListener(AuraTicker::onServerTick);
    }
}
