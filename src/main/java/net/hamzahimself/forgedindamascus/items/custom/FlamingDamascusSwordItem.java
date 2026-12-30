package net.hamzahimself.forgedindamascus.items.custom;

import net.minecraft.world.item.Tier;
import java.util.List;
import net.minecraft.world.InteractionResultHolder;
import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.data.ModDataComponents;
import net.hamzahimself.forgedindamascus.items.ModSwordItem;
import net.hamzahimself.forgedindamascus.sounds.ModSounds;
import net.hamzahimself.forgedindamascus.tags.items.CommonItemTags;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

public class FlamingDamascusSwordItem extends ModSwordItem {

    private static final ResourceLocation OVERHEAT_DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath("forgedindamascus", "flaming_sword_overheat_damage");
    private static final ResourceLocation OVERHEAT_SPEED_ID =
            ResourceLocation.fromNamespaceAndPath("forgedindamascus", "flaming_sword_overheat_speed");

    public FlamingDamascusSwordItem(Tier tier, Properties properties) {
        super(tier, properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);

        ItemStack offhand = player.getOffhandItem();
        boolean holdingShield = offhand.is(CommonItemTags.SHIELDS) || offhand.is(Items.SHIELD);
        if (holdingShield && !player.isShiftKeyDown()) {
            return InteractionResultHolder.pass(itemstack);
        }

        if (isOverheated(itemstack) || player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(itemstack);
        }

        if (level.isClientSide()) {
            return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.FLAMING_SWORD_OVERHEATED.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

        activateOverheat(itemstack, level);

        return InteractionResultHolder.sidedSuccess(itemstack, level.isClientSide());
    }

    @Override
    public void inventoryTick(ItemStack itemstack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide()) {
            return;
        }
        // only touch the stack once it ends, constant edits cancel Better Combat swings
        Long end = itemstack.get(ModDataComponents.FLAMING_SWORD_OVERHEAT_TICKS.get());
        if (end == null || level.getGameTime() < end) {
            return;
        }

        deactivateOverheat(itemstack);
        if (entity instanceof Player player) {
            player.getCooldowns().addCooldown(this, Config.FLAMING_SWORD_COOLDOWN_TICKS.get());
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !oldStack.is(newStack.getItem());
    }

    public static boolean isOverheated(ItemStack itemstack) {
        return itemstack.has(ModDataComponents.FLAMING_SWORD_OVERHEAT_TICKS.get());
    }

    private static void activateOverheat(ItemStack itemstack, Level level) {
        itemstack.set(ModDataComponents.FLAMING_SWORD_OVERHEAT_TICKS.get(),
                level.getGameTime() + Config.FLAMING_SWORD_OVERHEAT_DURATION_TICKS.get());

        AttributeModifier damageBonus = new AttributeModifier(
                OVERHEAT_DAMAGE_ID,
                Config.FLAMING_SWORD_OVERHEAT_DAMAGE_PERCENT.get() / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        AttributeModifier speedBonus = new AttributeModifier(
                OVERHEAT_SPEED_ID,
                Config.FLAMING_SWORD_OVERHEAT_SPEED_PERCENT.get() / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);

        ItemAttributeModifiers current = itemstack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        ItemAttributeModifiers overheated = current
                .withModifierAdded(Attributes.ATTACK_DAMAGE, damageBonus, EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(Attributes.ATTACK_SPEED, speedBonus, EquipmentSlotGroup.MAINHAND);
        itemstack.set(DataComponents.ATTRIBUTE_MODIFIERS, overheated);
    }

    private static void deactivateOverheat(ItemStack itemstack) {
        itemstack.remove(ModDataComponents.FLAMING_SWORD_OVERHEAT_TICKS.get());

        ItemAttributeModifiers current = itemstack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : current.modifiers()) {
            ResourceLocation modifierId = entry.modifier().id();
            if (modifierId.equals(OVERHEAT_DAMAGE_ID) || modifierId.equals(OVERHEAT_SPEED_ID)) {
                continue;
            }
            builder.add(entry.attribute(), entry.modifier(), entry.slot());
        }
        itemstack.set(DataComponents.ATTRIBUTE_MODIFIERS, builder.build());
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> lines, TooltipFlag tooltipFlag) {
        lines.add(Component.translatable("tooltip.forgedindamascus.flaming_sword"));
        lines.add(Component.translatable("tooltip.forgedindamascus.flaming_sword.boost",
                Config.orDefault(Config.FLAMING_SWORD_OVERHEAT_DAMAGE_PERCENT),
                Config.orDefault(Config.FLAMING_SWORD_OVERHEAT_SPEED_PERCENT),
                Config.orDefault(Config.FLAMING_SWORD_OVERHEAT_DURATION_TICKS) / 20));
        super.appendHoverText(itemStack, context, lines, tooltipFlag);
    }
}