package net.hamzahimself.forgedindamascus.client.entityrenders;

import net.hamzahimself.forgedindamascus.ForgedInDamascus;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

public class StarLanceModel {

    public static final ModelLayerLocation LAYER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(ForgedInDamascus.MOD_ID, "star_lance"), "main");

    // points down +z, 33 pixels long
    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("pommel", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-1.5F, -1.5F, -17F, 3, 3, 2), PartPose.ZERO);
        root.addOrReplaceChild("shaft", CubeListBuilder.create().texOffs(10, 0)
                .addBox(-1F, -1F, -15F, 2, 2, 23), PartPose.ZERO);
        root.addOrReplaceChild("guard_h", CubeListBuilder.create().texOffs(0, 25)
                .addBox(-5F, -1F, 6F, 10, 2, 2), PartPose.ZERO);
        root.addOrReplaceChild("guard_v", CubeListBuilder.create().texOffs(24, 25)
                .addBox(-1F, -5F, 6.25F, 2, 10, 2), PartPose.ZERO);
        root.addOrReplaceChild("collar", CubeListBuilder.create().texOffs(32, 25)
                .addBox(-2F, -2F, 8F, 4, 4, 2), PartPose.ZERO);
        root.addOrReplaceChild("blade_h", CubeListBuilder.create().texOffs(44, 25)
                .addBox(-4F, -1F, 10.5F, 8, 2, 2), PartPose.ZERO);
        root.addOrReplaceChild("blade_v", CubeListBuilder.create().texOffs(0, 37)
                .addBox(-1F, -4F, 10.75F, 2, 8, 2), PartPose.ZERO);
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(8, 37)
                .addBox(-2F, -2F, 10.25F, 4, 4, 3), PartPose.ZERO);
        root.addOrReplaceChild("tip", CubeListBuilder.create().texOffs(22, 37)
                .addBox(-1F, -1F, 13.25F, 2, 2, 3), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 128);
    }
}
