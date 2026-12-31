package net.hamzahimself.forgedindamascus.items.custom;

import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = ForgedInDamascus.MOD_ID)
public class ExplosiveSpearCombatEvents {

    @SubscribeEvent
    public static void onSpearHit(LivingDamageEvent.Post event) {
        DamageSource source = event.getSource();

        if (source.is(DamageTypes.EXPLOSION) || source.is(DamageTypes.PLAYER_EXPLOSION)) {
            return;
        }

        if (!(source.getEntity() instanceof Player player)) {
            return;
        }

        if (!player.isUsingItem()) {
            return;
        }

        ItemStack usedItem = player.getItemInHand(player.getUsedItemHand());
        var spear = Moditems.EXPLOSIVE_DAMASCUS_STEEL_SPEAR;
        if (!spear.isBound() || usedItem.getItem() != spear.get()) {
            return;
        }

        if (!(player.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        LivingEntity target = event.getEntity();
        float chargeDamage = event.getNewDamage();

        float explosionPower = (float) Mth.clamp(
                Config.EXPLOSIVE_SPEAR_BASE_EXPLOSION_POWER.get() + chargeDamage * Config.EXPLOSIVE_SPEAR_DAMAGE_TO_POWER_RATIO.get(),
                0.0,
                Config.EXPLOSIVE_SPEAR_MAX_EXPLOSION_POWER.get()
        );

        BlastUtil.explode(serverLevel, target.position(), explosionPower, explosionPower * 2.0F,
                Config.EXPLOSIVE_SPEAR_KNOCKBACK_STRENGTH.get(), player);
    }
}
