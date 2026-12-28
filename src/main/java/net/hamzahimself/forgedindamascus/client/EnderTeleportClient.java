package net.hamzahimself.forgedindamascus.client;

import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.hamzahimself.forgedindamascus.teleport.EnderTeleportServer;
import net.hamzahimself.forgedindamascus.teleport.TeleportPayload;
import net.hamzahimself.forgedindamascus.teleport.TeleportTargeting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = ForgedInDamascus.MOD_ID, value = Dist.CLIENT)
public class EnderTeleportClient {
    private static final int FADE_TICKS = 6;
    private static final int SIDES = 24;
    private static final float RADIUS = 0.5F;
    private static final float HEIGHT = 1.5F;

    private static boolean aiming;
    // stops a held right click from confirming instantly
    private static boolean waitRelease;
    private static int blackout;
    private static Vec3 marker;
    private static boolean markerValid;

    public static void onUse(Player player) {
        if (waitRelease || blackout > 0) {
            return;
        }
        waitRelease = true;
        if (!aiming) {
            aiming = true;
        } else if (player.isShiftKeyDown()) {
            aiming = false;
        } else {
            Vec3 target = TeleportTargeting.find(player);
            if (TeleportTargeting.isValid(player, target)) {
                PacketDistributor.sendToServer(new TeleportPayload(target));
                aiming = false;
                blackout = EnderTeleportServer.DELAY_TICKS + FADE_TICKS;
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            aiming = false;
            blackout = 0;
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        if (!mc.options.keyUse.isDown()) {
            waitRelease = false;
        }
        if (blackout > 0) {
            blackout--;
        }
        Item sword = Moditems.ENDER_DAMASCUS_STEEL_SWORD.get();
        if (!player.getMainHandItem().is(sword) && !player.getOffhandItem().is(sword)) {
            aiming = false;
        }
        if (aiming) {
            marker = TeleportTargeting.find(player);
            markerValid = TeleportTargeting.isValid(player, marker);
        } else {
            marker = null;
        }
    }

    // ground marker, only this client draws it
    @SubscribeEvent
    public static void renderMarker(RenderLevelStageEvent event) {
        if (!aiming || marker == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        float time = mc.player.tickCount + event.getPartialTick().getGameTimeDeltaPartialTick(false);
        Vec3 camera = event.getCamera().getPosition();
        String state = markerValid ? "valid" : "invalid";
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        PoseStack stack = event.getPoseStack();
        stack.pushPose();
        stack.translate(marker.x - camera.x, marker.y - camera.y + 0.02, marker.z - camera.z);

        // glowing wall
        RenderType wall = RenderType.entityTranslucentEmissive(texture("teleport_wall_" + state));
        VertexConsumer out = buffers.getBuffer(wall);
        for (int i = 0; i < SIDES; i++) {
            float a = (float) (Math.PI * 2 * i / SIDES);
            float b = (float) (Math.PI * 2 * (i + 1) / SIDES);
            float x1 = Mth.cos(a) * RADIUS, z1 = Mth.sin(a) * RADIUS;
            float x2 = Mth.cos(b) * RADIUS, z2 = Mth.sin(b) * RADIUS;
            float u1 = (float) i / SIDES, u2 = (float) (i + 1) / SIDES;
            vertex(out, stack.last(), x1, 0, z1, u1, 1);
            vertex(out, stack.last(), x2, 0, z2, u2, 1);
            vertex(out, stack.last(), x2, HEIGHT, z2, u2, 0);
            vertex(out, stack.last(), x1, HEIGHT, z1, u1, 0);
        }
        buffers.endBatch(wall);

        // spinning swirl on the floor
        stack.mulPose(Axis.YP.rotationDegrees(time * 4));
        RenderType floor = RenderType.entityTranslucentEmissive(texture("teleport_floor_" + state));
        out = buffers.getBuffer(floor);
        vertex(out, stack.last(), -RADIUS, 0, -RADIUS, 0, 0);
        vertex(out, stack.last(), -RADIUS, 0, RADIUS, 0, 1);
        vertex(out, stack.last(), RADIUS, 0, RADIUS, 1, 1);
        vertex(out, stack.last(), RADIUS, 0, -RADIUS, 1, 0);
        buffers.endBatch(floor);
        stack.popPose();
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "textures/effect/" + name + ".png");
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v) {
        out.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(pose, 0, 1, 0);
    }

    // placeholder blackout, fades in and back out
    public static void renderBlackout(GuiGraphics graphics, DeltaTracker delta) {
        if (blackout <= 0) {
            return;
        }
        int total = EnderTeleportServer.DELAY_TICKS + FADE_TICKS;
        float alpha = Math.min(1.0F, Math.min(total - blackout + 1, blackout) / (float) FADE_TICKS);
        graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), (int) (alpha * 255) << 24);
    }
}
