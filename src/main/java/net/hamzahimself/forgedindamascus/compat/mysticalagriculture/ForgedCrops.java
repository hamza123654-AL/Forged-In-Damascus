package net.hamzahimself.forgedindamascus.compat.mysticalagriculture;

import com.blakebr0.mysticalagriculture.api.IMysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.MysticalAgriculturePlugin;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.CropTextures;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;
import com.blakebr0.mysticalagriculture.api.crop.CropType;
import com.blakebr0.mysticalagriculture.api.lib.LazyIngredient;
import com.blakebr0.mysticalagriculture.api.registry.ICropRegistry;
import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.minecraft.resources.ResourceLocation;

// found by mystical agriculture itself, never loaded without it
@MysticalAgriculturePlugin
public class ForgedCrops implements IMysticalAgriculturePlugin {

    @Override
    public void onRegisterCrops(ICropRegistry registry) {
        registry.register(crop("cast_iron", CropTier.THREE, 0x8FB4E3));
        registry.register(crop("damascus_steel", CropTier.FIVE, 0x6F7B85));
    }

    @Override
    public void onPostRegisterCrops(ICropRegistry registry) {
        // MA only turns its pig iron seed on for tinkers
        Crop pigIron = registry.getCropById(
                ResourceLocation.fromNamespaceAndPath("mysticalagriculture", "pig_iron"));
        if (pigIron != null) {
            pigIron.setEnabled(true);
        }
    }

    private static Crop crop(String name, CropTier tier, int color) {
        // MA's blank textures, tinted
        CropTextures textures = new CropTextures(CropTextures.FLOWER_INGOT_BLANK, CropTextures.ESSENCE_INGOT_BLANK);
        return new Crop(ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, name),
                tier, CropType.RESOURCE, textures, color, LazyIngredient.tag("c:ingots/" + name));
    }
}
