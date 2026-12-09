package com.example.reticmod.client;

import com.example.reticmod.ReticMod;
import com.example.reticmod.entity.ReticulatedPythonEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Reticulated python model: a separate head (skull + snout + tongue) and a chain of
 * 26 short body segments that taper from neck to tail. Every segment is the child of the
 * one in front of it, so the small per-segment turns add up to a smooth slither / coil.
 * Each segment has its own UV block so the pattern runs continuously down the back
 * (layout must match tools/gen_textures.py).
 */
public class ReticModel<T extends ReticulatedPythonEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(ReticMod.MODID, "reticulated_python"), "main");

    private static final int SEGMENTS = 26;
    private static final float SEG_LEN = 4.0F;
    // head/neck pivot, in model pixels ahead of the entity origin (negative = forward)
    private static final float HEAD_Z = -16.0F;
    // width / height of each segment, neck (0) to tail tip (25)
    private static final int[] W = {4, 5, 6, 7, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 7, 7, 6, 6, 5, 4, 4, 3, 3, 2, 2, 2};
    private static final int[] H = {3, 4, 5, 6, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 6, 6, 5, 5, 4, 4, 3, 3, 2, 2, 2, 2};

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tongue;
    private final ModelPart[] segs = new ModelPart[SEGMENTS];

    public ReticModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tongue = this.head.getChild("snout").getChild("tongue");
        ModelPart prev = root;
        for (int i = 0; i < SEGMENTS; i++) {
            prev = prev.getChild("seg" + i);
            this.segs[i] = prev;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();

        PartDefinition headDef = rootDef.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -6.0F, 6.0F, 4.0F, 6.0F),
                PartPose.offset(0.0F, 24.0F, HEAD_Z));

        PartDefinition snoutDef = headDef.addOrReplaceChild("snout",
                CubeListBuilder.create().texOffs(0, 12).addBox(-2.0F, -3.0F, -3.0F, 4.0F, 3.0F, 3.0F),
                PartPose.offset(0.0F, 0.0F, -6.0F));

        snoutDef.addOrReplaceChild("tongue",
                CubeListBuilder.create().texOffs(16, 12).addBox(-0.5F, -1.5F, -4.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, -3.0F));

        PartDefinition prev = rootDef;
        for (int i = 0; i < SEGMENTS; i++) {
            int u = (i % 5) * 24;
            int v = 20 + (i / 5) * 12;
            prev = prev.addOrReplaceChild("seg" + i,
                    CubeListBuilder.create().texOffs(u, v)
                            .addBox(-W[i] / 2.0F, -H[i], 0.0F, W[i], H[i], SEG_LEN, new CubeDeformation(0.2F)),
                    PartPose.offset(0.0F, i == 0 ? 24.0F : 0.0F, i == 0 ? HEAD_Z : SEG_LEN));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        boolean resting = entity.isResting();
        float amp = Mth.clamp(limbSwingAmount * 1.6F, 0.0F, 1.0F);

        this.head.yRot = Mth.clamp(netHeadYaw, -45.0F, 45.0F) * Mth.DEG_TO_RAD;
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * Mth.DEG_TO_RAD - (resting ? 0.25F : 0.08F);

        for (int i = 0; i < SEGMENTS; i++) {
            if (resting) {
                this.segs[i].yRot = 0.30F;                       // coiled up
            } else {
                float slither = Mth.sin(limbSwing * 0.8F - i * 0.45F) * (0.05F + 0.17F * amp);
                float idle = Mth.sin(ageInTicks * 0.04F - i * 0.3F) * 0.04F;
                this.segs[i].yRot = slither + idle;
            }
        }
        // tongue flick every few seconds
        this.tongue.visible = (ageInTicks % 90.0F) < 10.0F;
    }
}
