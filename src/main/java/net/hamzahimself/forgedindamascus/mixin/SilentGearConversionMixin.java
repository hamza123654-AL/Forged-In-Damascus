package net.hamzahimself.forgedindamascus.mixin;

import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "net.silentchaos512.gear.crafting.recipe.ConversionRecipe", remap = false)
public class SilentGearConversionMixin {

    // silent gear copies every component, so old damage and mining speed stick
    @Redirect(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;applyComponents(Lnet/minecraft/core/component/DataComponentMap;)V"),
            require = 0)
    private void forgedindamascus$keepOnlyChanges(ItemStack result, DataComponentMap components,
            CraftingInput input, HolderLookup.Provider registries) {
        for (ItemStack stack : input.items()) {
            if (!stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem())
                    .getNamespace().equals(ForgedInDamascus.MOD_ID)) {
                // enchantments, name and wear still carry over
                result.applyComponents(stack.getComponentsPatch());
                return;
            }
        }
        result.applyComponents(components);
    }
}
