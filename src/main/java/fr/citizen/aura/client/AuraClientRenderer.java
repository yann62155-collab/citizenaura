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
import org.joml.Matrix4f;

@EventBusSubscriber(modid = "citizenaura", bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class AuraClientRenderer {
    private static final int SEGMENTS = 64;

    private AuraClientRenderer() {}

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Post event) {
        Player player = event.getEntity();
        AuraClientState.Aura aura = AuraClientState.get(player.getUUID());
        if (aura == null || player.isInvisible() || player.isSpectator()) return;

        PoseStack poseStack = event.getPoseStack();
        VertexConsumer out = event.getMultiBufferSource().getBuffer(RenderType.lines());
        PoseStack.Pose pose = poseStack.last();
        float partial = event.getPartialTick();
        float time = (player.tickCount + partial) * 0.045f;
        float height = player.getBbHeight();
        int rgb = aura.color();
        float r = ((rgb >> 16) & 255) / 255.0f;
        float g = ((rgb >> 8) & 255) / 255.0f;
        float b = (rgb & 255) / 255.0f;

        // Trois anneaux géométriques superposés : base runique, taille et couronne.
        ring(out, pose, 0.72f, 0.08f, time, r, g, b, 0.88f, 1.0f);
        ring(out, pose, 0.52f, height * 0.53f, -time * 1.35f, r, g, b, 0.72f, 0.72f);
        ring(out, pose, 0.38f, height + 0.12f, time * 1.8f, r, g, b, 0.95f, 0.58f);

        // Deux rubans hélicoïdaux fins donnent du volume sans particules.
        boolean electric = aura.style().equalsIgnoreCase("eclair");
        boolean spiral = aura.style().equalsIgnoreCase("spirale") || electric;
        if (spiral) {
            for (int strand = 0; strand < 2; strand++) {
                float previousX = 0, previousY = 0, previousZ = 0;
                for (int i = 0; i <= 48; i++) {
                    float progress = i / 48.0f;
                    float angle = time * (strand == 0 ? 1.7f : -1.35f)
                            + progress * (float) (Math.PI * 4.0) + strand * (float) Math.PI;
                    float radius = 0.48f + 0.12f * (float) Math.sin(progress * Math.PI);
                    float x = (float) Math.cos(angle) * radius;
                    float y = 0.12f + progress * (height + 0.25f);
                    float z = (float) Math.sin(angle) * radius;
                    if (i > 0) line(out, pose, previousX, previousY, previousZ, x, y, z,
                            r, g, b, electric ? 0.95f : 0.68f);
                    previousX = x; previousY = y; previousZ = z;
                }
            }
        }

        // Lignes verticales fines pour le style orbite / halo : structure 3D lisible.
        if (!spiral) {
            for (int i = 0; i < 8; i++) {
                float a = time + i * (float) (Math.PI / 4.0);
                float x = (float) Math.cos(a) * 0.62f;
                float z = (float) Math.sin(a) * 0.62f;
                line(out, pose, x, 0.12f, z, x * 0.55f, height * 0.5f, z * 0.55f,
                        r, g, b, 0.48f);
            }
        }
    }

    private static void ring(VertexConsumer out, PoseStack.Pose pose, float radius, float y,
                             float rotation, float r, float g, float b, float alpha, float scale) {
        for (int i = 0; i < SEGMENTS; i++) {
            float a1 = rotation + i * (float) (Math.PI * 2.0 / SEGMENTS);
            float a2 = rotation + (i + 1) * (float) (Math.PI * 2.0 / SEGMENTS);
            float x1 = (float) Math.cos(a1) * radius;
            float z1 = (float) Math.sin(a1) * radius;
            float x2 = (float) Math.cos(a2) * radius;
            float z2 = (float) Math.sin(a2) * radius;
            line(out, pose, x1, y, z1, x2, y, z2, r, g, b, alpha);
            if (i % 4 == 0) {
                float inner = radius * 0.78f;
                line(out, pose, x1 * inner / radius, y + 0.012f * scale, z1 * inner / radius,
                        x1, y, z1, r, g, b, alpha * 0.72f);
            }
        }
    }

    private static void line(VertexConsumer out, PoseStack.Pose pose,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float r, float g, float b, float alpha) {
        out.addVertex(pose, x1, y1, z1).setColor(r, g, b, alpha).setNormal(pose, 0.0f, 1.0f, 0.0f);
        out.addVertex(pose, x2, y2, z2).setColor(r, g, b, alpha).setNormal(pose, 0.0f, 1.0f, 0.0f);
    }
}
