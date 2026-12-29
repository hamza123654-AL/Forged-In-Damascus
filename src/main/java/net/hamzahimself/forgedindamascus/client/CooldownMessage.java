package net.hamzahimself.forgedindamascus.client;

import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.hamzahimself.forgedindamascus.tags.items.CommonItemTags;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;

//listen for the click
@EventBusSubscriber(modid = ForgedInDamascus.MOD_ID, value = Dist.CLIENT)
public class CooldownMessage {

    @SubscribeEvent
    public static void onUseKey(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (!event.isUseItem() || player == null) {
            return;
        }
        ItemStack stack = player.getItemInHand(event.getHand());
        int duration = cooldownOf(stack);
        if (duration <= 0 || !player.getCooldowns().isOnCooldown(stack.getItem())) {
            return;
        }
        ItemStack offhand = player.getOffhandItem();
        boolean blocking = offhand.is(CommonItemTags.SHIELDS) || offhand.is(Items.SHIELD);
        if (blocking && !player.isShiftKeyDown()) {
            return;
        }
        // don't nag when opening a chest or furnace
        if (!player.isShiftKeyDown() && mc.hitResult instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && player.level().getBlockState(hit.getBlockPos())
                        .getMenuProvider(player.level(), hit.getBlockPos()) != null) {
            return;
        }
        float left = player.getCooldowns().getCooldownPercent(stack.getItem(), 0.0F) * duration;
        player.displayClientMessage(Component.translatable("message.forgedindamascus.cooldown",
                (int) Math.ceil(left / 20.0F)), true);
    }

    private static int cooldownOf(ItemStack stack) {
        if (stack.is(Moditems.FLAMING_DAMASCUS_STEEL_SWORD.get())) {
            return Config.FLAMING_SWORD_COOLDOWN_TICKS.get();
        }
        if (stack.is(Moditems.STAR_DAMASCUS_STEEL_SWORD.get())) {
            return Config.STAR_SWORD_COOLDOWN_TICKS.get();
        }
        if (stack.is(Moditems.ENDER_DAMASCUS_STEEL_SWORD.get())) {
            return Config.ENDER_SWORD_COOLDOWN_TICKS.get();
        }
        if (stack.is(Moditems.FLAMING_DAMASCUS_STEEL_PICKAXE.get())) {
            return Config.FLAMING_PICKAXE_TOGGLE_COOLDOWN_TICKS.get();
        }
        return 0;
    }
}
