package com.example.reticmod.client;

import com.example.reticmod.ReticMod;
import com.example.reticmod.entity.ReticulatedPythonEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Chain of segments: each segment is a child of the one in front of it, so the
 * small per-segment turns add up into a slithering S-curve (or a coil when resting).
 */
public class ReticModel<T extends ReticulatedPythonEntity> extends HierarchicalModel<T> {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(new ResourceLocation(ReticMod.MODID, "reticulated_python"), "main");
    private static final int SEGMENTS = 18;

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart tongue;
    private final ModelPart[] segs = new ModelPart[SEGMENTS];

    public ReticModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.tongue = this.head.getChild("tongue");
        ModelPart prev = this.head;
        for (int i = 0; i < SEGMENTS; i++) {
            prev = prev.getChild("seg" + i);
            this.segs[i] = prev;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();

        PartDefinition headDef = rootDef.addOrReplaceChild("head",
                CubeListBuilder.create().texOffs(0, 0).addBox(-3.0F, -4.0F, -6.0F, 6.0F, 4.0F, 7.0F),
                PartPose.offset(0.0F, 24.0F, -18.0F));

        headDef.addOrReplaceChild("tongue",
                CubeListBuilder.create().texOffs(0, 46).addBox(-0.5F, -1.5F, -4.0F, 1.0F, 1.0F, 4.0F),
                PartPose.offset(0.0F, 0.0F, -6.0F));

        PartDefinition prev = headDef;
        for (int i = 0; i < SEGMENTS; i++) {
            float w;
            float h;
            int v;
            if (i < 12) {            // thick body
                w = 6.0F; h = 5.0F; v = 12;
            } else if (i < 16) {     // tail
                w = 4.0F; h = 4.0F; v = 24;
            } else {                 // tail tip
                w = 2.0F; h = 2.0F; v = 36;
            }
            prev = prev.addOrReplaceChild("seg" + i,
                    CubeListBuilder.create().texOffs(0, v).addBox(-w / 2.0F, -h, 0.0F, w, h, 6.0F),
                    PartPose.offset(0.0F, 0.0F, i == 0 ? 1.0F : 6.0F));
        }
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.head.yRot = Mth.clamp(netHeadYaw, -40.0F, 40.0F) * Mth.DEG_TO_RAD;
        this.head.xRot = Mth.clamp(headPitch, -25.0F, 25.0F) * Mth.DEG_TO_RAD;

        boolean resting = entity.isResting();
        float amp = Mth.clamp(limbSwingAmount * 1.6F, 0.0F, 1.0F);

        for (int i = 0; i < SEGMENTS; i++) {
            if (resting) {
                this.segs[i].yRot = 0.42F;                       // coiled up
            } else {
                float slither = Mth.sin(limbSwing * 0.8F - i * 0.6F) * (0.08F + 0.28F * amp);
                float idle = Mth.sin(ageInTicks * 0.04F - i * 0.35F) * 0.05F;
                this.segs[i].yRot = slither + idle;
            }
        }
        // tongue flick every few seconds
        this.tongue.visible = (ageInTicks % 90.0F) < 10.0F;
    }
}
