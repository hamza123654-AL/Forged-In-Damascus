package net.hamzahimself.forgedindamascus.items.custom;

import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.client.EnderTeleportClient;
import net.hamzahimself.forgedindamascus.items.ModSwordItem;
import net.hamzahimself.forgedindamascus.tags.items.CommonItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class EnderDamascusSwordItem extends ModSwordItem {

    public EnderDamascusSwordItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack offhand = player.getOffhandItem();
        boolean holdingShield = offhand.is(CommonItemTags.SHIELDS) || offhand.is(Items.SHIELD);
        if (holdingShield && !player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        // aiming is all client side, the server only hears about the confirm
        if (level.isClientSide()) {
            EnderTeleportClient.onUse(player);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.forgedindamascus.ender_sword"));
        lines.add(Component.translatable("tooltip.forgedindamascus.ender_sword.boost",
                Config.orDefault(Config.ENDER_SWORD_BOOST_PERCENT),
                Config.orDefault(Config.ENDER_SWORD_BOOST_TICKS) / 20.0F));
        super.appendHoverText(stack, context, lines, flag);
    }
}
