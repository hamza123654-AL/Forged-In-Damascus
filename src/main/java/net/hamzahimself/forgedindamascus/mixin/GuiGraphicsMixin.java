package net.hamzahimself.forgedindamascus.mixin;

import net.hamzahimself.forgedindamascus.items.Moditems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemCooldowns;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {

    // hides the white sweep on the flaming sword, the cooldown itself still runs
    @Redirect(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemCooldowns;getCooldownPercent(Lnet/minecraft/world/item/Item;F)F"))
    private float forgedindamascus$hideSweep(ItemCooldowns cooldowns, Item item, float partialTick) {
        if (item == Moditems.FLAMING_DAMASCUS_STEEL_SWORD.get()) {
            return 0.0F;
        }
        return cooldowns.getCooldownPercent(item, partialTick);
    }
}
