package com.example.reticmod.block;

import com.example.reticmod.ReticGenetics;
import com.example.reticmod.ReticRegistry;
import com.raspix.snekcraft.blocks.entity.SnakeEggBlockEntity;
import com.raspix.snekcraft.blocks.entity.eggs.SnakeEggBlock;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ReticEggBlock extends SnakeEggBlock {
    public ReticEggBlock(Properties properties) {
        super(properties);
    }

    @Override
    public EntityType<?> GetSnakeType() {
        return ReticRegistry.RETIC.get();
    }

    @Override
    public int getOffspringColor(CompoundTag tag) {
        return ReticGenetics.mixColor(tag.getInt("color"), tag.getInt("color_p2"), this.random::nextInt);
    }

    @Override
    public int getOffspringPattern(CompoundTag tag) {
        return ReticGenetics.mixPattern(tag.getInt("pattern"), tag.getInt("pattern_p2"), this.random::nextInt);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SnakeEggBlockEntity(ReticRegistry.RET_EGG_BE.get(), pos, state);
    }
}
