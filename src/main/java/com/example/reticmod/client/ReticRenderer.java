package com.example.reticmod.client;

import com.example.reticmod.ReticGenetics;
import com.example.reticmod.ReticMod;
import com.example.reticmod.entity.ReticulatedPythonEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class ReticRenderer extends MobRenderer<ReticulatedPythonEntity, ReticModel<ReticulatedPythonEntity>> {
    private static final ResourceLocation[][] TEXTURES =
            new ResourceLocation[ReticGenetics.PATTERN_FILES.length][ReticGenetics.COLOR_FILES.length];

    static {
        for (int p = 0; p < ReticGenetics.PATTERN_FILES.length; p++) {
            for (int c = 0; c < ReticGenetics.COLOR_FILES.length; c++) {
                TEXTURES[p][c] = new ResourceLocation(ReticMod.MODID,
                        "textures/entity/reticulated_python/" + ReticGenetics.PATTERN_FILES[p] + "_" + ReticGenetics.COLOR_FILES[c] + ".png");
            }
        }
    }

    public ReticRenderer(EntityRendererProvider.Context context) {
        super(context, new ReticModel<>(context.bakeLayer(ReticModel.LAYER)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(ReticulatedPythonEntity entity) {
        return TEXTURES[ReticGenetics.clampPattern(entity.getPattern())][ReticGenetics.clampColor(entity.getColor())];
    }

    @Override
    protected void scale(ReticulatedPythonEntity entity, PoseStack poseStack, float partialTick) {
        float s = entity.isBaby() ? 0.35F : 0.7F;
        poseStack.scale(s, s, s);
    }
}
