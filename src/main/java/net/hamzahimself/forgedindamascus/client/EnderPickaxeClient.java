package net.hamzahimself.forgedindamascus.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.entities.SpectralPickaxe;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.hamzahimself.forgedindamascus.items.custom.EnderPickaxeEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ForgedInDamascus.MOD_ID, value = Dist.CLIENT)
public class EnderPickaxeClient {

    private static boolean aiming;
    // stops a held right click from confirming instantly
    private static boolean waitRelease;
    private static BlockPos target;
    private static boolean valid;

    public static void onUse(Player player) {
        if (waitRelease) {
            return;
        }
        waitRelease = true;

        if (player.isShiftKeyDown()) {
            aiming = false;
            PacketDistributor.sendToServer(new EnderPickaxeEvents.Payload(BlockPos.ZERO, true));
        } else if (isOut(player)) {
            aiming = false;
        } else if (!aiming) {
            aiming = true;
            findTarget(player);
        } else if (target != null && valid) {
            PacketDistributor.sendToServer(new EnderPickaxeEvents.Payload(target, false));
            aiming = false;
        }
    }

    private static boolean isOut(Player player) {
        for (Entity entity : Minecraft.getInstance().level.entitiesForRendering()) {
            if (entity instanceof SpectralPickaxe pickaxe && pickaxe.getOwnerId() == player.getId()) {
                return true;
            }
        }
        return false;
    }

    private static void findTarget(Player player) {
        HitResult hit = player.pick(Config.ENDER_PICKAXE_RANGE.get(), 1.0F, false);
        if (hit instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK) {
            target = block.getBlockPos();
            valid = EnderPickaxeEvents.canTarget(player, target);
        } else {
            target = null;
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            aiming = false;
            return;
        }
        if (!mc.options.keyUse.isDown()) {
            waitRelease = false;
        }
        if (!player.getMainHandItem().is(Moditems.ENDER_DAMASCUS_STEEL_PICKAXE.get())) {
            aiming = false;
        }
        if (aiming) {
            findTarget(player);
        }
    }

    // textured frame around the block, only this player sees it
    @SubscribeEvent
    public static void renderOutline(RenderLevelStageEvent event) {
        if (!aiming || target == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        VoxelShape shape = mc.level.getBlockState(target).getShape(mc.level, target);
        if (shape.isEmpty()) {
            return;
        }
        AABB box = shape.bounds().move(target).inflate(0.01);
        Vec3 camera = event.getCamera().getPosition();

        RenderType type = RenderType.entityTranslucentEmissive(ResourceLocation.fromNamespaceAndPath(
                ForgedInDamascus.MOD_ID, "textures/effect/pickaxe_outline_" + (valid ? "valid" : "invalid") + ".png"));
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        VertexConsumer out = buffers.getBuffer(type);
        PoseStack stack = event.getPoseStack();
        stack.pushPose();
        stack.translate(-camera.x, -camera.y, -camera.z);
        for (Direction face : Direction.values()) {
            drawFace(out, stack.last(), box, face);
        }
        stack.popPose();
        buffers.endBatch(type);
    }

    private static void drawFace(VertexConsumer out, PoseStack.Pose pose, AABB box, Direction face) {
        Direction.Axis axis = face.getAxis();
        double fixed = face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? box.max(axis) : box.min(axis);
        Direction.Axis first = axis == Direction.Axis.X ? Direction.Axis.Y : Direction.Axis.X;
        Direction.Axis second = axis == Direction.Axis.Z ? Direction.Axis.Y : Direction.Axis.Z;
        int[][] corners = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};

        for (int[] corner : corners) {
            double a = corner[0] == 0 ? box.min(first) : box.max(first);
            double b = corner[1] == 0 ? box.min(second) : box.max(second);
            double x = axis == Direction.Axis.X ? fixed : a;
            double y = axis == Direction.Axis.Y ? fixed : first == Direction.Axis.Y ? a : b;
            double z = axis == Direction.Axis.Z ? fixed : b;
            out.addVertex(pose, (float) x, (float) y, (float) z)
                    .setColor(-1)
                    .setUv(corner[0], corner[1])
                    .setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(LightTexture.FULL_BRIGHT)
                    .setNormal(pose, 0.0F, 1.0F, 0.0F);
        }
    }
}
