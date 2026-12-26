package net.hamzahimself.forgedindamascus.compat.tinkers;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;

// burns like tinkers' molten metals
public class MoltenBlock extends LiquidBlock {
    private final int burnSeconds;
    private final float damage;

    public MoltenBlock(FlowingFluid fluid, Properties properties, int burnSeconds, float damage) {
        super(fluid, properties);
        this.burnSeconds = burnSeconds;
        this.damage = damage;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!entity.fireImmune() && entity.getFluidTypeHeight(fluid.getFluidType()) > 0) {
            entity.igniteForSeconds(burnSeconds);
            if (entity.hurt(entity.damageSources().lava(), damage)) {
                entity.playSound(SoundEvents.GENERIC_BURN, 0.4f, 2.0f + level.random.nextFloat() * 0.4f);
            }
        }
    }
}
