package fr.citizen.aura;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dessine les auras : effets ParticleStorm pour les joueurs qui ont le mod,
 * particules "dust" vanilla pour les autres (Geyser les traduit en particules colorées Bedrock).
 */
public final class AuraTicker {
    private static final int INTERVAL = 2; // toutes les 2 ticks (10 fois/s)
    private static final double VIEW_DIST = 48.0;

    /** Durée d'un effet ParticleStorm côté joueur (voir emitter_lifetime_expression) : renvoyé toutes les 2 s. */
    private static final int STORM_RESEND = 40;
    private record Sent(int tick, String sig) {}
    private static final Map<String, Sent> SENT = new HashMap<>();

    private AuraTicker() {}

    private static void storm(ServerPlayer viewer, ServerPlayer target, AuraData.Entry e, int tick) {
        String vars = StormBridge.vars(e);
        String sig = e.style().id() + "|" + vars;
        String key = target.getUUID() + ">" + viewer.getUUID();
        Sent last = SENT.get(key);
        if (last != null && last.sig().equals(sig) && tick - last.tick() < STORM_RESEND) return;
        for (String em : e.style().emitters()) StormBridge.send(viewer, target, em, vars);
        SENT.put(key, new Sent(tick, sig));
    }

    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int tick = server.getTickCount();
        boolean slowTick = tick % INTERVAL == 0;
        AuraData data = AuraData.get(server);
        if (tick % 200 == 0) SENT.values().removeIf(st -> tick - st.tick() > 100);
        if (data.all().isEmpty() && !fr.citizen.aura.api.CitizenAuraApi.hasAny()) return;

        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            // l'aura donnee par un admin (/aura donner) passe toujours avant une aura automatique (autre mod)
            AuraData.Entry e = data.get(p.getUUID());
            if (e == null) e = fr.citizen.aura.api.CitizenAuraApi.automatic(p.getUUID());
            if (e == null || p.isSpectator() || p.isInvisible()) continue;
            // Sécurité : l'aura n'appartient qu'au joueur choisi (UUID + pseudo),
            // même si un proxy/mod donne le même UUID à plusieurs joueurs.
            if (!p.getGameProfile().getName().equalsIgnoreCase(e.name())) continue;
            List<ServerPlayer> viewers = new ArrayList<>();
            for (ServerPlayer v : p.serverLevel().players()) {
                if (v.distanceToSqr(p) >= VIEW_DIST * VIEW_DIST) continue;
                if (StormBridge.canSee(v)) storm(v, p, e, tick);
                else viewers.add(v);
            }
            if (!viewers.isEmpty() && (slowTick || e.style().everyTick())) draw(viewers, p, e, tick);
        }
    }

    private static void draw(List<ServerPlayer> level, ServerPlayer p, AuraData.Entry e, int tick) {
        double x = p.getX(), y = p.getY(), z = p.getZ();
        float h = p.getBbHeight();
        float t = tick * 0.12f;
        var rnd = p.getRandom();

        switch (e.style()) {
            case ORBITE -> {
                // Lueur autour du corps
                for (int i = 0; i < 2; i++) {
                    double a = rnd.nextDouble() * Math.PI * 2, r = 0.35 + rnd.nextDouble() * 0.15;
                    send(level, color(e, tick, i), 1.1f, x + Math.cos(a) * r, y + rnd.nextDouble() * h, z + Math.sin(a) * r);
                }
                // 3 petites particules qui tournent à 3 hauteurs
                for (int i = 0; i < 3; i++) {
                    double a = (i % 2 == 0 ? t : -t) + i * (Math.PI * 2 / 3);
                    double hy = y + h * (0.25 + 0.3 * i);
                    send(level, color(e, tick, i + 3), 0.6f, x + Math.cos(a) * 0.75, hy, z + Math.sin(a) * 0.75);
                }
            }
            case SPIRALE -> {
                for (int k = 0; k < 2; k++) {
                    double prog = ((tick * 0.03) + k * 0.5) % 1.0;
                    double a = prog * Math.PI * 4 + k * Math.PI;
                    send(level, color(e, tick, k), 0.8f, x + Math.cos(a) * 0.6, y + prog * h, z + Math.sin(a) * 0.6);
                }
                double a = t * 1.5;
                send(level, color(e, tick, 5), 0.5f, x + Math.cos(a) * 0.85, y + h * 0.5, z + Math.sin(a) * 0.85);
            }
            case ECLAIR -> {
                // lueur legere autour du corps
                double ga = rnd.nextDouble() * Math.PI * 2;
                send(level, color(e, tick, 0), 0.9f, x + Math.cos(ga) * 0.4, y + rnd.nextDouble() * h, z + Math.sin(ga) * 0.4);
                // un eclair en zigzag de la tete aux pieds, une fois sur deux (effet de crepitement)
                if ((tick / INTERVAL) % 2 == 0) {
                    double a = rnd.nextDouble() * Math.PI * 2;
                    double px = x + Math.cos(a) * 0.55, pz = z + Math.sin(a) * 0.55, py = y + h + 0.35;
                    int steps = 6;
                    for (int s = 0; s < steps; s++) {
                        double na = a + (rnd.nextDouble() - 0.5) * 0.9;
                        double nr = 0.45 + rnd.nextDouble() * 0.35;
                        double nx = x + Math.cos(na) * nr, nz = z + Math.sin(na) * nr, ny = py - (h + 0.35) / steps;
                        for (int k = 0; k <= 2; k++) {
                            double f = k / 3.0;
                            send(level, color(e, tick, s), 0.55f, px + (nx - px) * f, py + (ny - py) * f, pz + (nz - pz) * f);
                        }
                        px = nx; py = ny; pz = nz; a = na;
                    }
                }
                // etincelle qui tourne autour de la tete
                double sa = t * 1.8;
                send(level, color(e, tick, 7), 0.5f, x + Math.cos(sa) * 0.5, y + h + 0.15, z + Math.sin(sa) * 0.5);
            }
            case FOUDRE -> {
                if (tick % 3 == 0) {
                    bolt(level, e, tick, rnd, x, y, z, h, 0.55 + rnd.nextDouble() * 0.3, 0.28f);
                    if (rnd.nextBoolean()) bolt(level, e, tick, rnd, x, y, z, h, 0.4, 0.25f);
                }
                if (rnd.nextFloat() < 0.6f) {
                    double a = rnd.nextDouble() * Math.PI * 2;
                    sendRaw(level, whiten(color(e, tick, 1), 0.5f), 0.2f,
                            x + Math.cos(a) * 0.32, y + rnd.nextDouble() * h, z + Math.sin(a) * 0.32);
                }
            }
            case FOUDRE_CALME -> {
                if (tick % 8 == 0) bolt(level, e, tick, rnd, x, y, z, h, 0.45 + rnd.nextDouble() * 0.2, 0.25f);
                double a = t * 0.8;
                sendRaw(level, color(e, tick, 2), 0.25f,
                        x + Math.cos(a) * 0.55, y + h * 0.5 + Math.sin(t * 0.4) * 0.5, z + Math.sin(a) * 0.55);
            }
            case HALO -> {
                for (int i = 0; i < 6; i++) {
                    double a = t * 0.5 + i * (Math.PI / 3);
                    send(level, color(e, tick, i), 0.7f, x + Math.cos(a) * 0.35, y + h + 0.3, z + Math.sin(a) * 0.35);
                }
                for (int i = 0; i < 2; i++) {
                    double a = t + i * Math.PI;
                    send(level, color(e, tick, i + 6), 0.6f, x + Math.cos(a) * 0.7, y + h * 0.5, z + Math.sin(a) * 0.7);
                }
            }
        }
    }

    private static final double BOLT_STEP = 0.035;

    /** Petit éclair en zigzag (3 à 5 segments, parfois une ramification) qui part du corps. */
    private static void bolt(List<ServerPlayer> v, AuraData.Entry e, int tick, RandomSource rnd,
                             double x, double y, double z, float h, double len, float size) {
        double a0 = rnd.nextDouble() * Math.PI * 2;
        double px = x + Math.cos(a0) * 0.3, py = y + 0.2 + rnd.nextDouble() * (h - 0.1), pz = z + Math.sin(a0) * 0.3;
        double[] dir = norm(Math.cos(a0), (rnd.nextDouble() - 0.5) * 1.6, Math.sin(a0));
        int segs = 3 + rnd.nextInt(3);
        double segLen = len / segs;
        int c = color(e, tick, rnd.nextInt(8));
        for (int i = 0; i < segs; i++) {
            double[] d = norm(dir[0] + (rnd.nextDouble() - 0.5) * 1.4, dir[1] + (rnd.nextDouble() - 0.5) * 1.4,
                    dir[2] + (rnd.nextDouble() - 0.5) * 1.4);
            double qx = px + d[0] * segLen, qy = py + d[1] * segLen, qz = pz + d[2] * segLen;
            int steps = Math.max(2, (int) Math.round(segLen / BOLT_STEP));
            for (int j = 0; j < steps; j++) {
                double f = (double) j / steps;
                int col = rnd.nextFloat() < 0.35f ? whiten(c, 0.7f) : c;
                sendRaw(v, col, size, px + (qx - px) * f, py + (qy - py) * f, pz + (qz - pz) * f);
            }
            if (i == 1 && rnd.nextBoolean()) {
                double[] b = norm(d[0] + (rnd.nextDouble() - 0.5) * 2, d[1] + (rnd.nextDouble() - 0.5) * 2,
                        d[2] + (rnd.nextDouble() - 0.5) * 2);
                int m = (int) Math.round(segLen * 0.7 / BOLT_STEP);
                for (int j = 0; j < m; j++)
                    sendRaw(v, c, size * 0.8f, qx + b[0] * j * BOLT_STEP, qy + b[1] * j * BOLT_STEP, qz + b[2] * j * BOLT_STEP);
            }
            px = qx; py = qy; pz = qz;
        }
    }

    private static double[] norm(double x, double y, double z) {
        double n = Math.sqrt(x * x + y * y + z * z);
        if (n < 1.0e-6) return new double[]{0, 1, 0};
        return new double[]{x / n, y / n, z / n};
    }

    private static int whiten(int rgb, float k) {
        int r = (rgb >> 16) & 0xFF, g = (rgb >> 8) & 0xFF, b = rgb & 0xFF;
        r = Math.round(r + (255 - r) * k); g = Math.round(g + (255 - g) * k); b = Math.round(b + (255 - b) * k);
        return (r << 16) | (g << 8) | b;
    }

    private static int color(AuraData.Entry e, int tick, int offset) {
        if (e.dual()) return ((offset + tick / 4) & 1) == 0 ? e.color() : e.color2();
        if (e.color() != AuraColors.RAINBOW) return e.color();
        float hue = ((tick * 0.01f) + offset * 0.08f) % 1.0f;
        return Mth.hsvToRgb(hue, 1.0f, 1.0f);
    }

    private static void send(List<ServerPlayer> viewers, int rgb, float size, double x, double y, double z) {
        sendRaw(viewers, rgb, size * 1.5f, x, y, z);
    }

    /** Taille exacte de la particule (0.01 à 4). */
    private static void sendRaw(List<ServerPlayer> viewers, int rgb, float size, double x, double y, double z) {
        Vector3f c = new Vector3f(((rgb >> 16) & 0xFF) / 255f, ((rgb >> 8) & 0xFF) / 255f, (rgb & 0xFF) / 255f);
        DustParticleOptions opt = new DustParticleOptions(c, Mth.clamp(size, 0.01f, 4.0f));
        // force = true : visible même si le joueur a mis les particules sur "Réduites"/"Minimales"
        for (ServerPlayer v : viewers)
            v.serverLevel().sendParticles(v, opt, true, x, y, z, 1, 0, 0, 0, 0);
    }
}
