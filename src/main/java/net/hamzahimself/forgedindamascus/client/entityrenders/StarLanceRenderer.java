package net.hamzahimself.forgedindamascus.client.entityrenders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.entities.StarLance;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class StarLanceRenderer extends EntityRenderer<StarLance> {

    private static final ResourceLocation TEXTURE = texture("star_lance");
    private static final ResourceLocation RIBBON = texture("star_lance_ribbon");

    private final ModelPart model;

    public StarLanceRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.model = context.bakeLayer(StarLanceModel.LAYER);
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID,
                "textures/entity/projectiles/" + name + ".png");
    }

    @Override
    public void render(StarLance entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        float time = entity.tickCount + partialTick;

        poseStack.pushPose();
        poseStack.translate(0.0F, entity.getBbHeight() / 2.0F, 0.0F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(partialTick, entity.yRotO, entity.getYRot())));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
        // model is about 2 blocks long at scale 1
        float scale = entity.getSize() / 2.0F;
        poseStack.scale(scale, scale, scale);

        model.render(poseStack, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

        VertexConsumer ribbon = buffers.getBuffer(RenderType.entityCutoutNoCull(RIBBON));
        drawRibbon(poseStack.last(), ribbon, time, 0.0F, -1);
        // second one is gold, half a turn behind
        drawRibbon(poseStack.last(), ribbon, time, Mth.PI, 0xFFFFDA52);

        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffers, packedLight);
    }

    private void drawRibbon(PoseStack.Pose pose, VertexConsumer consumer, float time, float phase, int color) {
        int steps = 24;
        float front = 5.0F;
        float back = -19.0F;
        for (int i = 0; i < steps; i++) {
            float z0 = Mth.lerp(i / (float) steps, front, back);
            float z1 = Mth.lerp((i + 1) / (float) steps, front, back);
            float u0 = i / 8.0F - time * 0.08F;
            float u1 = u0 + 1.0F / 8.0F;
            ribbonPoint(pose, consumer, z0, time, phase, 1.0F, u0, 0.0F, color);
            ribbonPoint(pose, consumer, z0, time, phase, -1.0F, u0, 1.0F, color);
            ribbonPoint(pose, consumer, z1, time, phase, -1.0F, u1, 1.0F, color);
            ribbonPoint(pose, consumer, z1, time, phase, 1.0F, u1, 0.0F, color);
        }
    }

    // side picks which edge of the strip
    private void ribbonPoint(PoseStack.Pose pose, VertexConsumer consumer, float z, float time,
                             float phase, float side, float u, float v, int color) {
        float fromFront = 5.0F - z;
        float angle = fromFront * 0.4F - time * 0.35F + phase;
        float radius = 2.5F + fromFront * 0.15F;
        float x = Mth.cos(angle) * radius;
        float y = Mth.sin(angle) * radius;
        consumer.addVertex(pose, x / 16.0F, y / 16.0F, (z + side * 1.1F) / 16.0F)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(StarLance entity) {
        return TEXTURE;
    }
}
