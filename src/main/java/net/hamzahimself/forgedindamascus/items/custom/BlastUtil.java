package net.hamzahimself.forgedindamascus.items.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

public class BlastUtil {

    // only hurts living things, blocks and drops are left alone
    public static void explode(ServerLevel level, Vec3 pos, float power, float maxDamage, double knockback,
                               @Nullable LivingEntity attacker) {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS,
                4.0F, (1.0F + (level.getRandom().nextFloat() - level.getRandom().nextFloat()) * 0.2F) * 0.7F);
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y, pos.z, 3, 0.5, 0.5, 0.5, 0.0);

        if (power <= 0.0F) {
            return;
        }

        DamageSource explosionDamage = level.damageSources().explosion(null, attacker);
        AABB blastArea = new AABB(pos, pos).inflate(power);

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, blastArea)) {
            if (entity == attacker) {
                continue;
            }

            double distance = entity.position().distanceTo(pos);
            if (distance >= power) {
                continue;
            }

            float falloff = 1.0F - (float) (distance / power);
            entity.hurt(explosionDamage, maxDamage * falloff);
            entity.knockback(falloff * knockback, pos.x - entity.getX(), pos.z - entity.getZ());
        }
    }
}
