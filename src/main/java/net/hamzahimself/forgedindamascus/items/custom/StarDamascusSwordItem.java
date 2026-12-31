package net.hamzahimself.forgedindamascus.items.custom;

import net.minecraft.world.item.Tier;
import java.util.List;
import net.minecraft.world.InteractionResultHolder;
import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.entities.ModEntityTypes;
import net.hamzahimself.forgedindamascus.entities.StarLance;
import net.hamzahimself.forgedindamascus.items.ModSwordItem;
import net.hamzahimself.forgedindamascus.sounds.ModSounds;
import net.hamzahimself.forgedindamascus.tags.items.CommonItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class StarDamascusSwordItem extends ModSwordItem {

    private static final float MIN_CHARGE = 0.25F;
    private static final double LANCE_SPEED = 2.0;

    public StarDamascusSwordItem(Tier tier, Properties properties) {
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

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(itemstack);
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(itemstack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    // 0 to 1
    public static float charge(float usedTicks) {
        return Math.min(usedTicks / Config.STAR_SWORD_CHARGE_TICKS.get(), 1.0F);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        float charge = charge(getUseDuration(stack, entity) - timeLeft);
        // a quick tap does nothing
        if (charge < MIN_CHARGE || !(entity instanceof Player player) || level.isClientSide()) {
            return;
        }

        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.STAR_SWORD_USE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);

        StarLance lance = new StarLance(ModEntityTypes.STAR_LANCE.get(), level);
        lance.setSize((float) (Config.STAR_SWORD_LANCE_MAX_SIZE.get() * charge));
        Vec3 look = player.getLookAngle();
        lance.moveTo(player.getX() + look.x, player.getEyeY() - 0.45 + look.y, player.getZ() + look.z,
                player.getYRot(), player.getXRot());
        lance.launch(player, look.scale(LANCE_SPEED),
                (float) (Config.STAR_SWORD_LANCE_DAMAGE.get() * charge),
                (float) (Config.STAR_SWORD_LANCE_EXPLOSION_POWER.get() * charge));
        level.addFreshEntity(lance);

        player.getCooldowns().addCooldown(this, Config.STAR_SWORD_COOLDOWN_TICKS.get());
    }

    @Override
    public void appendHoverText(ItemStack itemStack, TooltipContext context, List<Component> lines, TooltipFlag tooltipFlag) {
        lines.add(Component.translatable("tooltip.forgedindamascus.stardamascussword"));
        super.appendHoverText(itemStack, context, lines, tooltipFlag);
    }
}