package net.hamzahimself.forgedindamascus.entities;

import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.hamzahimself.forgedindamascus.items.custom.EnderPickaxeEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public class SpectralPickaxe extends Entity {

    private static final EntityDataAccessor<BlockPos> TARGET =
            SynchedEntityData.defineId(SpectralPickaxe.class, EntityDataSerializers.BLOCK_POS);
    private static final EntityDataAccessor<Integer> OWNER =
            SynchedEntityData.defineId(SpectralPickaxe.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RETURNING =
            SynchedEntityData.defineId(SpectralPickaxe.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> SHOWN =
            SynchedEntityData.defineId(SpectralPickaxe.class, EntityDataSerializers.ITEM_STACK);

    private final List<ItemStack> carried = new ArrayList<>();
    private int experience;
    private Block targetBlock;

    public SpectralPickaxe(EntityType<? extends SpectralPickaxe> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public void launch(ServerPlayer player, BlockPos pos) {
        this.entityData.set(OWNER, player.getId());
        this.entityData.set(TARGET, pos);
        this.targetBlock = player.level().getBlockState(pos).getBlock();
        Vec3 start = player.getEyePosition().add(player.getLookAngle());
        this.setPos(start.x, start.y - 0.5, start.z);
    }

    public int getOwnerId() {
        return this.entityData.get(OWNER);
    }

    public ItemStack getShownItem() {
        return this.entityData.get(SHOWN);
    }

    public boolean isReturning() {
        return this.entityData.get(RETURNING);
    }

    public void recall() {
        this.entityData.set(RETURNING, true);
    }

    public void carry(ItemStack stack) {
        this.carried.add(stack.copy());
        if (getShownItem().isEmpty()) {
            this.entityData.set(SHOWN, stack.copy());
        }
    }

    public void addExperience(int amount) {
        this.experience += amount;
    }

    // both sides run the same flight, which keeps it smooth
    @Override
    public void tick() {
        super.tick();
        Entity owner = this.level().getEntity(getOwnerId());
        if (owner == null) {
            return;
        }
        boolean server = !this.level().isClientSide();
        // putting the pickaxe away calls it back
        if (server && !isReturning() && owner instanceof ServerPlayer player
                && !player.getMainHandItem().is(Moditems.ENDER_DAMASCUS_STEEL_PICKAXE.get())) {
            recall();
        }

        Vec3 goal = isReturning()
                ? owner.getEyePosition().subtract(0.0, 0.55, 0.0)
                : Vec3.atCenterOf(this.entityData.get(TARGET)).subtract(0.0, 0.25, 0.0);
        Vec3 step = goal.subtract(this.position());
        double speed = Config.ENDER_PICKAXE_SPEED.get();

        if (step.length() > speed) {
            this.setPos(this.position().add(step.normalize().scale(speed)));
            return;
        }
        this.setPos(goal);
        if (!server || !(owner instanceof ServerPlayer player)) {
            return;
        }
        if (isReturning()) {
            finish(player);
        } else {
            mine(player);
            recall();
        }
    }

    private void mine(ServerPlayer player) {
        BlockPos pos = this.entityData.get(TARGET);
        BlockState state = this.level().getBlockState(pos);
        // skip if something else is there now
        if (!state.is(this.targetBlock) || !EnderPickaxeEvents.canTarget(player, pos)) {
            return;
        }
        EnderPickaxeEvents.breakFor(this, player, pos);
        if (this.level().getBlockState(pos) != state) {
            // the breaker doesn't get the break effect on their own
            player.connection.send(new ClientboundLevelEventPacket(2001, pos, Block.getId(state), false));
        }
    }

    // hands everything over and disappears
    public void finish(ServerPlayer player) {
        boolean alive = player.isAlive();
        for (ItemStack stack : this.carried) {
            if (alive) {
                player.getInventory().add(stack);
                if (!stack.isEmpty()) {
                    player.drop(stack, false);
                }
            } else {
                this.level().addFreshEntity(new ItemEntity(this.level(), getX(), getY(), getZ(), stack));
            }
        }
        if (this.experience > 0 && this.level() instanceof net.minecraft.server.level.ServerLevel level) {
            ExperienceOrb.award(level, alive ? player.position() : this.position(), this.experience);
        }
        if (!this.carried.isEmpty() && alive) {
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4F, 1.4F);
        }
        this.carried.clear();
        this.experience = 0;
        this.discard();
    }

    // position comes from our own tick
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TARGET, BlockPos.ZERO);
        builder.define(OWNER, -1);
        builder.define(RETURNING, false);
        builder.define(SHOWN, ItemStack.EMPTY);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
    }
}
