package net.hamzahimself.forgedindamascus.items.custom;

import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.entities.ModEntityTypes;
import net.hamzahimself.forgedindamascus.entities.SpectralPickaxe;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = ForgedInDamascus.MOD_ID)
public class EnderPickaxeEvents {

    // one spectral pickaxe per player
    private static final Map<UUID, SpectralPickaxe> ACTIVE = new HashMap<>();
    // set while a spectral pickaxe is breaking, so it gets the drops
    private static SpectralPickaxe breaking;

    public record Payload(BlockPos pos, boolean recall) implements CustomPacketPayload {
        public static final Type<Payload> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "ender_pickaxe"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Payload> CODEC = StreamCodec.of(
                (buf, payload) -> {
                    buf.writeBlockPos(payload.pos());
                    buf.writeBoolean(payload.recall());
                },
                buf -> new Payload(buf.readBlockPos(), buf.readBoolean()));

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Payload.TYPE, Payload.CODEC, EnderPickaxeEvents::handle);
    }

    // used by both sides
    public static boolean canTarget(Player player, BlockPos pos) {
        ItemStack tool = player.getMainHandItem();
        BlockState state = player.level().getBlockState(pos);
        double range = Config.ENDER_PICKAXE_RANGE.get() + 1.5;
        return tool.is(Moditems.ENDER_DAMASCUS_STEEL_PICKAXE.get())
                && !state.isAir()
                && state.getDestroySpeed(player.level(), pos) >= 0
                && (!state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state))
                && player.mayBuild()
                && player.getEyePosition().distanceToSqr(Vec3.atCenterOf(pos)) <= range * range;
    }

    private static void handle(Payload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player) || !player.isAlive()) {
            return;
        }
        SpectralPickaxe current = ACTIVE.get(player.getUUID());
        if (current != null && !current.isRemoved()) {
            if (payload.recall()) {
                current.recall();
            }
            return;
        }
        if (payload.recall() || !player.level().isLoaded(payload.pos()) || !canTarget(player, payload.pos())
                || !player.level().mayInteract(player, payload.pos())) {
            return;
        }
        SpectralPickaxe pickaxe = new SpectralPickaxe(ModEntityTypes.SPECTRAL_PICKAXE.get(), player.level());
        pickaxe.launch(player, payload.pos());
        player.level().addFreshEntity(pickaxe);
        ACTIVE.put(player.getUUID(), pickaxe);
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDER_EYE_LAUNCH, SoundSource.PLAYERS, 1.0F, 1.4F);
    }

    // goes through the normal breaking code, so enchantments, durability and claims all apply
    public static void breakFor(SpectralPickaxe pickaxe, ServerPlayer player, BlockPos pos) {
        breaking = pickaxe;
        try {
            player.gameMode.destroyBlock(pos);
        } finally {
            breaking = null;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer player)
                || !(event.getTool().getItem() instanceof EnderDamascusSteelPickaxeItem)) {
            return;
        }
        if (breaking != null) {
            for (ItemEntity drop : event.getDrops()) {
                breaking.carry(drop.getItem());
            }
            breaking.addExperience(event.getDroppedExperience());
            event.getDrops().clear();
            event.setDroppedExperience(0);
            return;
        }
        // whatever doesn't fit still drops
        event.getDrops().removeIf(drop -> {
            ItemStack stack = drop.getItem();
            int before = stack.getCount();
            player.getInventory().add(stack);
            if (stack.getCount() < before) {
                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2F, 1.6F);
            }
            return stack.isEmpty();
        });
    }

    // catches anything that would strand the pickaxe with items on it
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        SpectralPickaxe pickaxe = ACTIVE.get(player.getUUID());
        if (pickaxe == null) {
            return;
        }
        double leash = Config.ENDER_PICKAXE_RANGE.get() + 16.0;
        if (pickaxe.isRemoved() || !player.isAlive() || pickaxe.level() != player.level()
                || pickaxe.distanceToSqr(player) > leash * leash) {
            pickaxe.finish(player);
            ACTIVE.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        SpectralPickaxe pickaxe = ACTIVE.remove(event.getEntity().getUUID());
        if (pickaxe != null && event.getEntity() instanceof ServerPlayer player) {
            pickaxe.finish(player);
        }
    }
}
