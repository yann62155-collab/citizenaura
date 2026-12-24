package fr.citizen.aura;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;
import org.slf4j.Logger;

import java.lang.reflect.Constructor;
import java.util.Locale;

/**
 * Auras dessinées par ParticleStorm (effets au format Bedrock, textures Ars Nouveau) pour les joueurs qui ont le mod.
 * Les autres joueurs (console via Geyser, PC sans ParticleStorm) gardent les particules vanilla.
 * Liaison par réflexion : ParticleStorm reste facultatif.
 */
final class StormBridge {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static boolean resolved;
    private static Constructor<?> packetCtor, expCtor;
    private static CustomPacketPayload.Type<?> type;

    private StormBridge() {}

    static boolean available() {
        if (resolved) return packetCtor != null;
        resolved = true;
        if (!ModList.get().isLoaded("particlestorm")) return false;
        try {
            Class<?> pkt = Class.forName("org.mesdag.particlestorm.network.EmitterCreationPacketS2C");
            Class<?> exp = Class.forName("org.mesdag.particlestorm.data.molang.MolangExp");
            Constructor<?> pc = pkt.getConstructor(ResourceLocation.class, Vector3f.class, exp, int.class);
            expCtor = exp.getConstructor(String.class);
            type = (CustomPacketPayload.Type<?>) pkt.getField("TYPE").get(null);
            packetCtor = pc;
            LOGGER.info("Citizen Aura : effets ParticleStorm activés.");
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            packetCtor = null;
            LOGGER.warn("Citizen Aura : ParticleStorm incompatible, particules vanilla utilisées ({}).", e.toString());
        }
        return packetCtor != null;
    }

    static boolean canSee(ServerPlayer viewer) {
        if (!available()) return false;
        try {
            return viewer.connection.hasChannel(type);
        } catch (RuntimeException e) {
            return false;
        }
    }

    static String vars(AuraData.Entry e) {
        boolean rainbow = e.color() == AuraColors.RAINBOW;
        int c1 = rainbow ? 0xFFFFFF : e.color();
        int c2 = e.dual() ? e.color2() : c1;
        return String.format(Locale.ROOT,
                "variable.cr=%.3f;variable.cg=%.3f;variable.cb=%.3f;variable.cr2=%.3f;variable.cg2=%.3f;variable.cb2=%.3f;variable.rb=%d;",
                ch(c1, 16), ch(c1, 8), ch(c1, 0), ch(c2, 16), ch(c2, 8), ch(c2, 0), rainbow ? 1 : 0);
    }

    private static float ch(int rgb, int shift) { return ((rgb >> shift) & 0xFF) / 255f; }

    static void send(ServerPlayer viewer, ServerPlayer target, String emitter, String vars) {
        try {
            Object exp = expCtor.newInstance(vars);
            Object pkt = packetCtor.newInstance(ResourceLocation.fromNamespaceAndPath(CitizenAura.MOD_ID, emitter),
                    new Vector3f((float) target.getX(), (float) target.getY(), (float) target.getZ()), exp, target.getId());
            PacketDistributor.sendToPlayer(viewer, (CustomPacketPayload) pkt);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.debug("Citizen Aura : envoi ParticleStorm impossible : {}", e.toString());
        }
    }
}
