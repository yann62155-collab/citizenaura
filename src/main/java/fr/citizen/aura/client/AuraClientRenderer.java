package fr.citizen.aura.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.citizen.aura.network.AuraClientState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

@EventBusSubscriber(modid = "citizenaura", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class AuraClientRenderer {
    private static final int SEGMENTS = 72;
    private static final int RUNES = 12;
    private static final int[] WING_SIDES = {-1, 1};

    private AuraClientRenderer() {}

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        AuraClientState.Aura aura = AuraClientState.get(player.getUUID());
        if (aura == null || player.isInvisible() || player.isSpectator()) return;

        event.getPoseStack().pushPose();
        try {
        event.getPoseStack().scale(aura.scale(), aura.scale(), aura.scale());
        PoseStack.Pose pose = event.getPoseStack().last();
        VertexConsumer out = event.getMultiBufferSource().getBuffer(RenderType.lines());
        float partial = event.getPartialTick();
        float time = (player.tickCount + partial) * 0.045f * aura.speed();
        float height = player.getBbHeight();
        double horizontalSpeed = player.getDeltaMovement().horizontalDistance();
        float motion = (float) Math.min(1.0, horizontalSpeed * 5.0);
        float pulse = 0.82f + 0.18f * (float) Math.sin(time * 2.4f);
        float intensity = Math.min(1.0f, pulse + motion * 0.22f) * aura.intensity();
        float radiusBoost = 1.0f + motion * 0.10f;

        int rgb = aura.color();
        float r = ((rgb >> 16) & 255) / 255.0f;
        float g = ((rgb >> 8) & 255) / 255.0f;
        float b = (rgb & 255) / 255.0f;
        int secondary = aura.secondaryColor();
        float sr = ((secondary >> 16) & 255) / 255.0f;
        float sg = ((secondary >> 8) & 255) / 255.0f;
        float sb = (secondary & 255) / 255.0f;

        // Socle runique : double cercle, repères radiaux et glyphes angulaires.
        ring(out, pose, 0.84f * radiusBoost, 0.052f, time * 0.24f, r, g, b, 0.16f * intensity);
        ring(out, pose, 0.81f * radiusBoost, 0.054f, time * 0.24f, r, g, b, 0.30f * intensity);
        ring(out, pose, 0.78f * radiusBoost, 0.057f, time * 0.32f, r, g, b, 0.92f * intensity);
        ring(out, pose, 0.58f, 0.075f, -time * 0.62f, r, g, b, 0.42f * intensity);
        runeMarks(out, pose, time, sr, sg, sb, intensity);
        ring(out, pose, 0.69f, 0.062f, -time * 0.42f, sr, sg, sb, 0.82f * intensity);

        // Couronne au niveau du torse et halo supérieur.
        ring(out, pose, 0.53f, height * 0.54f, -time * 1.15f, r, g, b, 0.68f * intensity);
        ring(out, pose, 0.39f, height + 0.14f, time * 1.65f, r, g, b, 0.92f * intensity);

        boolean electric = aura.style().equalsIgnoreCase("eclair");
        boolean dragon = aura.style().equalsIgnoreCase("dragon");
        boolean spiral = aura.style().equalsIgnoreCase("spirale") || dragon;
        if (electric) {
            // L'éclair possède sa propre silhouette : arcs verticaux, fourches et retours au sol.
            // On évite l'hélice orbitale qui donnait l'impression de simples lignes tournantes.
            lightning(out, pose, time, height, r, g, b, sr, sg, sb, intensity, motion);
            lightningBranches(out, pose, time, height, r, g, b, sr, sg, sb, intensity);
        } else if (spiral) {
            helix(out, pose, time, height, r, g, b, intensity, false);
        } else {
            orbitSpokes(out, pose, time, height, r, g, b, intensity);
        }
        if (dragon) {
            dragonWings(out, pose, time, height, r, g, b, intensity);
            dragonCrest(out, pose, height, r, g, b, intensity);
        }
        } finally {
            event.getPoseStack().popPose();
        }
    }

    private static void runeMarks(VertexConsumer out, PoseStack.Pose pose, float time,
                                  float r, float g, float b, float intensity) {
        for (int i = 0; i < RUNES; i++) {
            float angle = time * 0.32f + i * (float) (Math.PI * 2.0 / RUNES);
            float c = (float) Math.cos(angle);
            float s = (float) Math.sin(angle);
            float outer = 0.77f;
            float inner = 0.61f;
            line(out, pose, c * inner, 0.06f, s * inner,
                    c * outer, 0.06f, s * outer, r, g, b, 0.95f * intensity);
            float side = (i % 2 == 0 ? 1.0f : -1.0f) * 0.055f;
            float px = -s * side;
            float pz = c * side;
            line(out, pose, c * 0.69f + px, 0.065f, s * 0.69f + pz,
                    c * 0.69f - px, 0.065f, s * 0.69f - pz,
                    r, g, b, 0.72f * intensity);
        }
    }

    private static void helix(VertexConsumer out, PoseStack.Pose pose, float time, float height,
                              float r, float g, float b, float intensity, boolean electric) {
        for (int strand = 0; strand < 2; strand++) {
            float px = 0, py = 0, pz = 0;
            for (int i = 0; i <= 56; i++) {
                float progress = i / 56.0f;
                float angle = time * (strand == 0 ? 1.7f : -1.35f)
                        + progress * (float) (Math.PI * 4.0) + strand * (float) Math.PI;
                float radius = 0.48f + 0.13f * (float) Math.sin(progress * Math.PI);
                float x = (float) Math.cos(angle) * radius;
                float y = 0.12f + progress * (height + 0.24f);
                float z = (float) Math.sin(angle) * radius;
                if (i > 0) line(out, pose, px, py, pz, x, y, z,
                        r, g, b, (electric ? 0.98f : 0.66f) * intensity);
                px = x; py = y; pz = z;
            }
        }
    }

    private static void orbitSpokes(VertexConsumer out, PoseStack.Pose pose, float time, float height,
                                    float r, float g, float b, float intensity) {
        for (int i = 0; i < 10; i++) {
            float a = time + i * (float) (Math.PI / 5.0);
            float x = (float) Math.cos(a) * 0.65f;
            float z = (float) Math.sin(a) * 0.65f;
            line(out, pose, x, 0.12f, z, x * 0.58f, height * 0.52f, z * 0.58f,
                    r, g, b, 0.52f * intensity);
        }
    }

    private static void lightning(VertexConsumer out, PoseStack.Pose pose, float time, float height,
                                  float r, float g, float b, float sr, float sg, float sb,
                                  float intensity, float motion) {
        // Trois décharges principales serpentent autour du corps, avec un tracé différent à chaque frame.
        // Le chemin est construit en segments cassés, pas en spirale régulière.
        float flicker = 0.62f + 0.38f * (float) Math.abs(Math.sin(time * 17.0f));
        int bolts = 3 + (motion > 0.18f ? 2 : 0);
        for (int bolt = 0; bolt < bolts; bolt++) {
            float base = time * (0.32f + bolt * 0.07f) + bolt * (float) (Math.PI * 2.0 / bolts);
            float px = (float) Math.cos(base) * 0.36f;
            float py = 0.08f;
            float pz = (float) Math.sin(base) * 0.36f;
            int steps = 11;
            for (int step = 1; step <= steps; step++) {
                float t = step / (float) steps;
                float jitterA = (float) Math.sin(time * 13.0f + bolt * 31.7f + step * 19.3f);
                float jitterB = (float) Math.cos(time * 11.0f + bolt * 17.1f + step * 27.9f);
                float angle = base + jitterA * 0.42f;
                float radius = 0.38f + 0.18f * (float) Math.sin(step * 8.7f + bolt * 4.1f + time * 2.0f);
                float nx = (float) Math.cos(angle) * radius + jitterB * 0.045f;
                float ny = 0.08f + t * (height + 0.30f);
                float nz = (float) Math.sin(angle) * radius + jitterA * 0.045f;

                // Halo coloré, cœur clair et petites étincelles aux cassures.
                line(out, pose, px, py, pz, nx, ny, nz, r, g, b, 0.52f * intensity * flicker);
                line(out, pose, px * 0.985f, py, pz * 0.985f, nx * 0.985f, ny, nz * 0.985f,
                        sr, sg, sb, 0.96f * intensity * flicker);
                if (step % 3 == 0) {
                    float fork = (float) Math.sin(time * 21.0f + bolt * 8.0f + step * 3.0f);
                    float bx = nx + (float) Math.cos(angle + fork) * (0.16f + motion * 0.08f);
                    float bz = nz + (float) Math.sin(angle + fork) * (0.16f + motion * 0.08f);
                    float by = ny + 0.10f + (float) Math.cos(time * 15.0f + step) * 0.07f;
                    line(out, pose, nx, ny, nz, bx, by, bz, r, g, b, 0.82f * intensity * flicker);
                    line(out, pose, nx, ny, nz, bx, by, bz, sr, sg, sb, 0.72f * intensity * flicker);
                }
                px = nx; py = ny; pz = nz;
            }
        }

        // Décharges courtes qui claquent depuis les pieds et remontent le long des jambes.
        for (int side : WING_SIDES) {
            float x = side * 0.18f;
            float z = 0.02f;
            for (int i = 0; i < 4; i++) {
                float nx = x + side * (0.07f + i * 0.035f);
                float ny = 0.10f + i * 0.16f;
                float nz = z + (float) Math.sin(time * 18.0f + i * 5.0f + side) * 0.13f;
                line(out, pose, x, 0.06f + i * 0.12f, z, nx, ny, nz,
                        sr, sg, sb, 0.85f * intensity * flicker);
                x = nx; z = nz;
            }
        }
    }

    private static void lightningBranches(VertexConsumer out, PoseStack.Pose pose, float time, float height,
                                          float r, float g, float b, float sr, float sg, float sb,
                                          float intensity) {
        // Fourches irrégulières qui partent des décharges principales vers l'extérieur.
        for (int i = 0; i < 12; i++) {
            float angle = time * 0.38f + i * (float) (Math.PI * 2.0 / 12.0);
            float y = height * (0.12f + (i % 5) * 0.16f);
            float radius = 0.32f + (i % 3) * 0.045f;
            float x = (float) Math.cos(angle) * radius;
            float z = (float) Math.sin(angle) * radius;
            float direction = (i % 2 == 0 ? 1.0f : -1.0f);
            float midX = x + (float) Math.cos(angle + direction * 0.65f) * 0.16f;
            float midY = y + 0.10f + (float) Math.sin(time * 16.0f + i * 4.0f) * 0.08f;
            float midZ = z + (float) Math.sin(angle + direction * 0.65f) * 0.16f;
            float endX = midX + (float) Math.cos(angle - direction * 0.9f) * 0.14f;
            float endY = Math.min(height + 0.24f, midY + 0.18f);
            float endZ = midZ + (float) Math.sin(angle - direction * 0.9f) * 0.14f;
            line(out, pose, x, y, z, midX, midY, midZ, r, g, b, 0.70f * intensity);
            line(out, pose, midX, midY, midZ, endX, endY, endZ, r, g, b, 0.70f * intensity);
            line(out, pose, x, y, z, midX, midY, midZ, sr, sg, sb, 0.95f * intensity);
            line(out, pose, midX, midY, midZ, endX, endY, endZ, sr, sg, sb, 0.90f * intensity);
        }
    }

    private static void dragonWings(VertexConsumer out, PoseStack.Pose pose, float time, float height,
                                    float r, float g, float b, float intensity) {
        float flap = (float) Math.sin(time * 2.0f) * 0.10f;
        for (int side : WING_SIDES) {
            float rootX = side * 0.18f, rootY = height * 0.68f;
            float tipX = side * (1.05f + flap), tipY = height * 0.92f + flap, tipZ = -0.22f;
            line(out, pose, rootX, rootY, 0.02f, side * 0.56f, rootY + 0.30f, -0.10f, r, g, b, 0.95f * intensity);
            line(out, pose, side * 0.56f, rootY + 0.30f, -0.10f, tipX, tipY, tipZ, r, g, b, 0.88f * intensity);
            line(out, pose, rootX, rootY, 0.02f, tipX, tipY, tipZ, r, g, b, 0.55f * intensity);
            for (int rib = 1; rib <= 3; rib++) {
                float t = rib / 4.0f;
                line(out, pose, rootX, rootY, 0.02f, side * (0.34f + t * 0.62f), rootY + 0.22f * (1.0f - t),
                        -0.12f - t * 0.12f, r, g, b, 0.72f * intensity);
            }
        }
        float px = 0, py = 0.32f, pz = 0.22f;
        for (int i = 1; i <= 28; i++) {
            float t = i / 28.0f, a = time * 1.8f + t * (float) Math.PI * 2.2f;
            float x = (float) Math.cos(a) * (0.16f + t * 0.25f);
            float y = 0.32f - t * 0.27f;
            float z = 0.22f + (float) Math.sin(a) * (0.16f + t * 0.20f);
            line(out, pose, px, py, pz, x, y, z, r, g, b, 0.75f * intensity);
            px = x; py = y; pz = z;
        }
    }

    private static void dragonCrest(VertexConsumer out, PoseStack.Pose pose, float height,
                                    float r, float g, float b, float intensity) {
        float y = height + 0.12f;
        line(out, pose, -0.12f, y, 0.0f, -0.25f, y + 0.22f, -0.02f, r, g, b, 0.95f * intensity);
        line(out, pose, 0.12f, y, 0.0f, 0.25f, y + 0.22f, -0.02f, r, g, b, 0.95f * intensity);
        line(out, pose, -0.25f, y + 0.22f, -0.02f, 0.0f, y + 0.10f, 0.02f, r, g, b, 0.72f * intensity);
        line(out, pose, 0.25f, y + 0.22f, -0.02f, 0.0f, y + 0.10f, 0.02f, r, g, b, 0.72f * intensity);
    }
    private static void ring(VertexConsumer out, PoseStack.Pose pose, float radius, float y,
                             float rotation, float r, float g, float b, float alpha) {
        for (int i = 0; i < SEGMENTS; i++) {
            float a1 = rotation + i * (float) (Math.PI * 2.0 / SEGMENTS);
            float a2 = rotation + (i + 1) * (float) (Math.PI * 2.0 / SEGMENTS);
            line(out, pose, (float) Math.cos(a1) * radius, y, (float) Math.sin(a1) * radius,
                    (float) Math.cos(a2) * radius, y, (float) Math.sin(a2) * radius,
                    r, g, b, alpha);
        }
    }

    private static void line(VertexConsumer out, PoseStack.Pose pose,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float r, float g, float b, float alpha) {
        out.addVertex(pose, x1, y1, z1).setColor(r, g, b, alpha).setNormal(pose, 0.0f, 1.0f, 0.0f);
        out.addVertex(pose, x2, y2, z2).setColor(r, g, b, alpha).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }
}
