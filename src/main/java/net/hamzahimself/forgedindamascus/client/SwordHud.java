package net.hamzahimself.forgedindamascus.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.data.ModDataComponents;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.hamzahimself.forgedindamascus.items.custom.StarDamascusSwordItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class SwordHud {
    private static final ResourceLocation GAUGE = texture("flaming_gauge");
    private static final ResourceLocation GAUGE_HOT = texture("flaming_gauge_overheated");
    private static final ResourceLocation STAR = texture("star_bar");
    private static final ResourceLocation SHULKER = texture("shulker_bar");

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.options.hideGui || player.isSpectator()) {
            return;
        }
        float partial = delta.getGameTimeDeltaPartialTick(false);
        if (!draw(graphics, player, player.getMainHandItem(), partial)) {
            draw(graphics, player, player.getOffhandItem(), partial);
        }
    }

    private static boolean draw(GuiGraphics graphics, Player player, ItemStack stack, float partial) {
        float ready = 1.0F - player.getCooldowns().getCooldownPercent(stack.getItem(), partial);
        boolean cooling = player.getCooldowns().isOnCooldown(stack.getItem());
        boolean overheated = stack.has(ModDataComponents.FLAMING_SWORD_OVERHEAT_TICKS.get());
        boolean charging = player.isUsingItem() && player.getUseItem() == stack
                && stack.is(Moditems.STAR_DAMASCUS_STEEL_SWORD.get());
        // hidden unless something is going on
        if (!cooling && !overheated && !charging) {
            return false;
        }
        // bottom right corner
        int right = graphics.guiWidth() - 4;
        int bottom = graphics.guiHeight() - 4;
        RenderSystem.enableBlend();

        if (stack.is(Moditems.FLAMING_DAMASCUS_STEEL_SWORD.get())) {
            Long end = stack.get(ModDataComponents.FLAMING_SWORD_OVERHEAT_TICKS.get());
            if (end == null) {
                blit(graphics, GAUGE, right - 30, bottom - 48, 26, 40, step(ready), 11);
            } else {
                float left = (end - player.level().getGameTime() - partial)
                        / (float) Config.FLAMING_SWORD_OVERHEAT_DURATION_TICKS.get();
                int fire = (player.tickCount / 2) % 8;
                // bigger canvas, the dial stays where it was
                blit(graphics, GAUGE_HOT, right - 34, bottom - 56, 34, 56, step(left) * 8 + fire, 88);
            }
        } else if (stack.is(Moditems.STAR_DAMASCUS_STEEL_SWORD.get())) {
            // fills while charging, refills during cooldown
            float fill = charging ? StarDamascusSwordItem.charge(player.getTicksUsingItem() + partial) : ready;
            blit(graphics, STAR, right - 61, bottom - 13, 61, 13, step(fill), 11);
        } else if (stack.is(Moditems.ENDER_DAMASCUS_STEEL_SWORD.get())) {
            blit(graphics, SHULKER, right - 20, bottom - 35, 20, 35, step(ready), 11);
        } else {
            return false;
        }
        return true;
    }

    private static int step(float value) {
        return Mth.clamp(Math.round(value * 10), 0, 10);
    }

    // textures are vertical frame strips
    private static void blit(GuiGraphics graphics, ResourceLocation texture, int x, int y,
            int width, int height, int frame, int frames) {
        graphics.blit(texture, x, y, 0, frame * height, width, height, width, height * frames);
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "textures/gui/hud/" + name + ".png");
    }
}