package net.hamzahimself.forgedindamascus.items.custom;

import net.hamzahimself.forgedindamascus.client.EnderPickaxeClient;
import net.hamzahimself.forgedindamascus.tags.items.CommonItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class EnderDamascusSteelPickaxeItem extends PickaxeItem {

    public EnderDamascusSteelPickaxeItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ItemStack offhand = player.getOffhandItem();
        boolean holdingShield = offhand.is(CommonItemTags.SHIELDS) || offhand.is(Items.SHIELD);
        if (hand != InteractionHand.MAIN_HAND || holdingShield && !player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(stack);
        }
        // aiming is client side, the server only hears launch and recall
        if (level.isClientSide()) {
            EnderPickaxeClient.onUse(player);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.forgedindamascus.ender_pickaxe"));
        lines.add(Component.translatable("tooltip.forgedindamascus.ender_pickaxe.pickup"));
        super.appendHoverText(stack, context, lines, flag);
    }
}
