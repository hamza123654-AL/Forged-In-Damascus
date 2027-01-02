package net.hamzahimself.forgedindamascus.client.entityrenders;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.entities.SpectralPickaxe;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

public class SpectralPickaxeRenderer extends EntityRenderer<SpectralPickaxe> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            ForgedInDamascus.MOD_ID, "textures/entity/projectiles/spectral_pickaxe.png");
    private static final int FRAMES = 16;

    private final ItemRenderer items;

    public SpectralPickaxeRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(SpectralPickaxe entity, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int packedLight) {
        float time = entity.tickCount + partialTick;
        double dx = entity.getX() - entity.xo;
        double dz = entity.getZ() - entity.zo;
        float heading = (float) Math.toDegrees(Math.atan2(dx, dz));

        poseStack.pushPose();
        poseStack.translate(0.0F, 0.25F, 0.0F);

        // spins like a thrown axe, along the way it's flying
        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(heading - 90.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(time * (entity.isReturning() ? 30.0F : -30.0F)));
        float v0 = (int) (time / 3.0F) % FRAMES / (float) FRAMES;
        float v1 = v0 + 1.0F / FRAMES;
        VertexConsumer out = buffers.getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        PoseStack.Pose pose = poseStack.last();
        vertex(out, pose, -0.5F, -0.5F, 0.0F, v1);
        vertex(out, pose, 0.5F, -0.5F, 1.0F, v1);
        vertex(out, pose, 0.5F, 0.5F, 1.0F, v0);
        vertex(out, pose, -0.5F, 0.5F, 0.0F, v0);
        poseStack.popPose();

        if (!entity.getShownItem().isEmpty()) {
            poseStack.translate(0.0F, -0.45F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(time * 6.0F));
            items.renderStatic(entity.getShownItem(), ItemDisplayContext.GROUND, packedLight,
                    OverlayTexture.NO_OVERLAY, poseStack, buffers, entity.level(), entity.getId());
        }
        poseStack.popPose();
        super.render(entity, yaw, partialTick, poseStack, buffers, packedLight);
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float u, float v) {
        out.addVertex(pose, x, y, 0.0F)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(SpectralPickaxe entity) {
        return TEXTURE;
    }
}
