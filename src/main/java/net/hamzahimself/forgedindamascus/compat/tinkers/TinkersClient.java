package net.hamzahimself.forgedindamascus.compat.tinkers;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.model.DynamicFluidContainerModel;

public class TinkersClient {
    // tinkers' grey molten textures, tinted per metal
    private static final ResourceLocation STILL =
            ResourceLocation.fromNamespaceAndPath("tconstruct", "fluid/molten/still");
    private static final ResourceLocation FLOWING =
            ResourceLocation.fromNamespaceAndPath("tconstruct", "fluid/molten/flowing");

    public static void registerFluids(RegisterClientExtensionsEvent event) {
        for (TinkersFluids.Molten molten : new TinkersFluids.Molten[]{TinkersFluids.DAMASCUS_STEEL, TinkersFluids.CAST_IRON}) {
            event.registerFluidType(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return STILL;
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return FLOWING;
                }

                @Override
                public int getTintColor() {
                    return molten.color;
                }
            }, molten.type.get());
        }
    }

    public static void registerBucketColors(RegisterColorHandlersEvent.Item event) {
        event.register(new DynamicFluidContainerModel.Colors(),
                TinkersFluids.DAMASCUS_STEEL.bucket.get(), TinkersFluids.CAST_IRON.bucket.get());
    }
}
