package net.hamzahimself.forgedindamascus.teleport;

import net.hamzahimself.forgedindamascus.Config;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@EventBusSubscriber(modid = ForgedInDamascus.MOD_ID)
public class EnderTeleportServer {
    public static final int DELAY_TICKS = 20;
    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    private static final ResourceLocation BOOST_ID =
            ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "ender_sword_boost");
    // ticks of boost left
    private static final Map<UUID, Integer> BOOSTS = new HashMap<>();

    private record Pending(Vec3 target, ResourceKey<Level> dimension, long time) {}

    public static void handle(TeleportPayload payload, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }
        Item sword = Moditems.ENDER_DAMASCUS_STEEL_SWORD.get();
        boolean holding = player.getMainHandItem().is(sword) || player.getOffhandItem().is(sword);
        if (!holding || !player.isAlive() || player.getCooldowns().isOnCooldown(sword)
                || !TeleportTargeting.isValid(player, payload.target())) {
            return;
        }
        player.getCooldowns().addCooldown(sword, Config.ENDER_SWORD_COOLDOWN_TICKS.get());
        PENDING.put(player.getUUID(), new Pending(payload.target(), player.level().dimension(),
                player.level().getGameTime() + DELAY_TICKS));
        player.level().playSound(null, payload.target().x, payload.target().y, payload.target().z,
                SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 0.3F, 2.0F);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        tickBoost(player);
        Pending pending = PENDING.get(player.getUUID());
        if (pending == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!player.isAlive() || level.dimension() != pending.dimension()) {
            PENDING.remove(player.getUUID());
            return;
        }
        Vec3 to = pending.target();
        // placeholder warning, everyone can see it
        level.sendParticles(ParticleTypes.PORTAL, to.x, to.y + 1, to.z, 6, 0.2, 0.5, 0.2, 0.1);
        if (level.getGameTime() < pending.time()) {
            return;
        }
        PENDING.remove(player.getUUID());
        if (!TeleportTargeting.canStand(player, to)) {
            return;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
        player.stopRiding();
        player.teleportTo(to.x, to.y, to.z);
        player.resetFallDistance();
        BOOSTS.put(player.getUUID(), Config.ENDER_SWORD_BOOST_TICKS.get());
        level.playSound(null, to.x, to.y, to.z,
                SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    // only while the ender sword is in the main hand
    private static void tickBoost(ServerPlayer player) {
        AttributeInstance damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damage == null) {
            return;
        }
        int left = BOOSTS.getOrDefault(player.getUUID(), 0);
        if (left > 0 && player.isAlive()) {
            BOOSTS.put(player.getUUID(), left - 1);
        } else {
            BOOSTS.remove(player.getUUID());
        }
        if (left > 0 && player.getMainHandItem().is(Moditems.ENDER_DAMASCUS_STEEL_SWORD.get())) {
            damage.addOrUpdateTransientModifier(new AttributeModifier(BOOST_ID,
                    Config.ENDER_SWORD_BOOST_PERCENT.get() / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (damage.hasModifier(BOOST_ID)) {
            damage.removeModifier(BOOST_ID);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PENDING.remove(event.getEntity().getUUID());
        BOOSTS.remove(event.getEntity().getUUID());
    }
}
