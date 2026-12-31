package net.hamzahimself.forgedindamascus.entities;

import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.items.custom.BlastUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// summoned ones are just for show, shot ones carry damage
public class StarLance extends Entity {

    private static final EntityDataAccessor<Float> SIZE =
            SynchedEntityData.defineId(StarLance.class, EntityDataSerializers.FLOAT);
    private static final int MAX_FLIGHT_TICKS = 600;
    private static final int SHOT_LIFE_TICKS = 40;

    private LivingEntity owner;
    private float damage;
    private float blastPower;

    public StarLance(EntityType<? extends StarLance> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void launch(LivingEntity shooter, Vec3 velocity, float damage, float blastPower) {
        this.owner = shooter;
        this.damage = damage;
        this.blastPower = blastPower;
        this.setDeltaMovement(velocity);
    }

    // length in blocks
    public float getSize() {
        return this.entityData.get(SIZE);
    }

    public void setSize(float size) {
        this.entityData.set(SIZE, Mth.clamp(size, 0.5F, 6.0F));
    }

    @Override
    public void tick() {
        super.tick();
        Vec3 motion = this.getDeltaMovement();
        if (motion.lengthSqr() > 1.0E-6) {
            if (this.level() instanceof ServerLevel serverLevel && this.damage > 0.0F
                    && checkImpact(serverLevel, motion)) {
                return;
            }
            this.setPos(this.position().add(motion));
            if (!this.level().isClientSide() && this.tickCount > MAX_FLIGHT_TICKS) {
                this.discard();
                return;
            }
        }
        if (this.level().isClientSide()) {
            spawnSparks();
        }
    }

    // ends on a mob, a block, or when it runs out of time
    private boolean checkImpact(ServerLevel level, Vec3 motion) {
        Vec3 center = this.position().add(0.0, this.getBbHeight() / 2.0, 0.0);
        // first tick starts at the eyes so point blank shots still land
        Vec3 start = this.tickCount == 1 && this.owner != null ? this.owner.getEyePosition() : center;
        Vec3 end = center.add(motion).add(motion.normalize().scale(getSize() / 2.0));

        BlockHitResult block = level.clip(new ClipContext(start, end,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (block.getType() != HitResult.Type.MISS) {
            end = block.getLocation();
        }

        float reach = getSize() * 0.25F;
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, this, start, end,
                new AABB(start, end).inflate(reach + 1.0),
                target -> target != this.owner && target instanceof LivingEntity
                        && target.isAlive() && !target.isSpectator(),
                reach);

        if (hit != null) {
            Entity target = hit.getEntity();
            target.hurt(this.damageSources().mobProjectile(this, this.owner), this.damage);
            explode(level, target.position());
        } else if (block.getType() != HitResult.Type.MISS) {
            // nudge out of the block so the blast is on the open side
            explode(level, end.subtract(motion.normalize().scale(0.25)));
        } else if (this.tickCount >= SHOT_LIFE_TICKS) {
            explode(level, center);
        } else {
            return false;
        }
        return true;
    }

    private void explode(ServerLevel level, Vec3 pos) {
        // small lances just hit
        if (getSize() >= Config.STAR_SWORD_EXPLOSION_MIN_SIZE.get()) {
            float blastDamage = this.damage * Config.STAR_SWORD_EXPLOSION_DAMAGE_PERCENT.get() / 100.0F;
            BlastUtil.explode(level, pos, this.blastPower, blastDamage,
                    Config.EXPLOSIVE_SPEAR_KNOCKBACK_STRENGTH.get(), this.owner);
        }
        this.discard();
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.setDeltaMovement(packet.getXa(), packet.getYa(), packet.getZa());
    }

    private void spawnSparks() {
        if (this.random.nextInt(3) != 0) {
            return;
        }
        float size = getSize();
        Vec3 pos = this.position()
                .subtract(Vec3.directionFromRotation(this.getXRot(), this.getYRot()).scale(size * 0.45));
        double spread = size * 0.25;
        this.level().addParticle(ParticleTypes.END_ROD,
                pos.x + (this.random.nextDouble() - 0.5) * spread,
                pos.y + (this.random.nextDouble() - 0.5) * spread,
                pos.z + (this.random.nextDouble() - 0.5) * spread,
                0.0, 0.0, 0.0);
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(getSize());
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        return distance < 128.0 * 128.0;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, 1.0F);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("Size")) {
            setSize(tag.getFloat("Size"));
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("Size", getSize());
    }
}
