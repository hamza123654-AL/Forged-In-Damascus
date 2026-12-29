package net.hamzahimself.forgedindamascus.teleport;

import net.hamzahimself.forgedindamascus.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

// shared so the client and server agree on what's valid
public class TeleportTargeting {
    private static final int MAX_DROP = 4;

    // server config, synced to clients
    public static int range() {
        return Config.ENDER_SWORD_RANGE.get();
    }

    public static Vec3 find(Player player) {
        HitResult hit = player.pick(range(), 1.0F, false);
        BlockPos pos = BlockPos.containing(hit.getLocation());
        if (hit instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK) {
            pos = block.getBlockPos().relative(block.getDirection());
            if (block.getDirection() == Direction.DOWN) {
                pos = pos.below();
            }
        }
        // snap down to the floor
        Level level = player.level();
        for (int i = 0; i < MAX_DROP && Double.isNaN(floorHeight(level, pos)); i++) {
            pos = pos.below();
        }
        double floor = floorHeight(level, pos);
        return new Vec3(pos.getX() + 0.5, Double.isNaN(floor) ? pos.getY() : floor, pos.getZ() + 0.5);
    }

    // y to stand on inside or just under this block, NaN if there's nothing
    private static double floorHeight(Level level, BlockPos pos) {
        for (BlockPos check : new BlockPos[]{pos, pos.below()}) {
            var shape = level.getBlockState(check).getCollisionShape(level, check);
            if (!shape.isEmpty()) {
                double top = check.getY() + shape.max(Direction.Axis.Y);
                if (top >= pos.getY() && top < pos.getY() + 1) {
                    return top;
                }
            }
        }
        return Double.NaN;
    }

    public static boolean canStand(Player player, Vec3 target) {
        Level level = player.level();
        BlockPos pos = BlockPos.containing(target);
        AABB box = player.getDimensions(Pose.STANDING).makeBoundingBox(target);
        return level.isLoaded(pos)
                && level.getWorldBorder().isWithinBounds(pos)
                && !Double.isNaN(floorHeight(level, pos))
                && level.noCollision(player, box)
                && !level.getFluidState(pos).is(net.minecraft.tags.FluidTags.LAVA);
    }

    public static boolean isValid(Player player, Vec3 target) {
        return player.position().distanceTo(target) <= range() + 2
                && canStand(player, target)
                && (canSee(player, target.add(0, 0.2, 0)) || canSee(player, target.add(0, 1.6, 0)));
    }

    // no teleporting through walls
    private static boolean canSee(Player player, Vec3 point) {
        return player.level().clip(new ClipContext(player.getEyePosition(), point,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }
}
