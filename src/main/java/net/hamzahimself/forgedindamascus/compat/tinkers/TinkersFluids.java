package net.hamzahimself.forgedindamascus.compat.tinkers;

import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FlowingFluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

// only registered when tinkers is installed
public class TinkersFluids {
    private static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, ForgedInDamascus.MOD_ID);
    private static final DeferredRegister<net.minecraft.world.level.material.Fluid> FLUIDS =
            DeferredRegister.create(Registries.FLUID, ForgedInDamascus.MOD_ID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ForgedInDamascus.MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ForgedInDamascus.MOD_ID);

    public static final Molten DAMASCUS_STEEL = new Molten("molten_damascus_steel", 1523, 0xFF9DB4D6, 12, 5f);
    public static final Molten CAST_IRON = new Molten("molten_cast_iron", 1123, 0xFF4F8FE6, 10, 4f);

    public static class Molten {
        public final int color;
        public final DeferredHolder<FluidType, FluidType> type;
        public final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> still;
        public final DeferredHolder<net.minecraft.world.level.material.Fluid, FlowingFluid> flowing;
        public final DeferredHolder<net.minecraft.world.level.block.Block, LiquidBlock> block;
        public final DeferredHolder<Item, BucketItem> bucket;

        private Molten(String name, int kelvin, int color, int burnSeconds, float damage) {
            this.color = color;
            type = TYPES.register(name, () -> new FluidType(FluidType.Properties.create()
                    .temperature(kelvin).density(2000).viscosity(10000).lightLevel(12).canSwim(false)));
            still = FLUIDS.register(name, () -> new BaseFlowingFluid.Source(properties()));
            flowing = FLUIDS.register("flowing_" + name, () -> new BaseFlowingFluid.Flowing(properties()));
            block = BLOCKS.register(name, () -> new MoltenBlock(still.get(),
                    BlockBehaviour.Properties.ofFullCopy(Blocks.LAVA), burnSeconds, damage));
            bucket = ITEMS.register(name + "_bucket", () -> new BucketItem(still.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        }

        private BaseFlowingFluid.Properties properties() {
            return new BaseFlowingFluid.Properties(type, still, flowing)
                    .block(block).bucket(bucket).tickRate(30).levelDecreasePerBlock(2);
        }
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        FLUIDS.register(bus);
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
