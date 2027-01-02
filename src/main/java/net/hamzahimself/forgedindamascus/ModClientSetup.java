package net.hamzahimself.forgedindamascus;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.hamzahimself.forgedindamascus.client.entityrenders.StarLanceModel;
import net.hamzahimself.forgedindamascus.client.entityrenders.StarLanceRenderer;
import net.hamzahimself.forgedindamascus.client.entityrenders.SpectralPickaxeRenderer;
import net.hamzahimself.forgedindamascus.entities.ModEntityTypes;
import net.hamzahimself.forgedindamascus.items.Moditems;
import net.hamzahimself.forgedindamascus.items.custom.FlamingDamascusSwordItem;
import net.hamzahimself.forgedindamascus.items.custom.FlamingDamascusSteelPickaxeItem;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.hamzahimself.forgedindamascus.client.CokeKilnScreen;
import net.hamzahimself.forgedindamascus.client.ForgeFurnaceScreen;
import net.hamzahimself.forgedindamascus.menu.ModMenuTypes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.hamzahimself.forgedindamascus.client.SwordHud;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.hamzahimself.forgedindamascus.client.EnderTeleportClient;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.hamzahimself.forgedindamascus.compat.tinkers.TinkersClient;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = ForgedInDamascus.MOD_ID, value = Dist.CLIENT)
public class ModClientSetup {
    private static final ResourceLocation ACTIVE =
            ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "active");

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.STAR_LANCE.get(), StarLanceRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SPECTRAL_PICKAXE.get(), SpectralPickaxeRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.MOLOTOV_COCKTAIL.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.DYNAMITE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntityTypes.SPONGE_BALL.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(StarLanceModel.LAYER, StarLanceModel::createLayer);
    }

    // swaps the item texture, see the overrides in models/item
    @SubscribeEvent
    public static void registerItemProperties(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ItemProperties.register(Moditems.CAST_IRON_SKILLET.get(), ACTIVE,
                    (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1 : 0);
            ItemProperties.register(Moditems.FLAMING_DAMASCUS_STEEL_SWORD.get(), ACTIVE,
                    (stack, level, entity, seed) -> FlamingDamascusSwordItem.isOverheated(stack) ? 1 : 0);
            ItemProperties.register(Moditems.FLAMING_DAMASCUS_STEEL_PICKAXE.get(), ACTIVE,
                    (stack, level, entity, seed) -> FlamingDamascusSteelPickaxeItem.isSmelting(stack) ? 1 : 0);
        });
    }

    @SubscribeEvent
    public static void registerFluidLooks(RegisterClientExtensionsEvent event) {
        if (ModList.get().isLoaded("tconstruct")) {
            TinkersClient.registerFluids(event);
        }
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        if (ModList.get().isLoaded("tconstruct")) {
            TinkersClient.registerBucketColors(event);
        }
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.AIR_LEVEL,
                ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "sword_hud"), SwordHud::render);
        event.registerAboveAll(ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "ender_transition"),
                EnderTeleportClient::renderTransition);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenuTypes.FORGE_FURNACE_MENU.get(), ForgeFurnaceScreen::new);
        event.register(ModMenuTypes.COKE_KILN_MENU.get(), CokeKilnScreen::new);
    }
}
