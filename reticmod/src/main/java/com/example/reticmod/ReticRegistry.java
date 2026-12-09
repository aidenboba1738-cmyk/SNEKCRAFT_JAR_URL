package com.example.reticmod;

import com.example.reticmod.block.ReticEggBlock;
import com.example.reticmod.entity.ReticulatedPythonEntity;
import com.raspix.snekcraft.blocks.entity.SnakeEggBlockEntity;
import com.raspix.snekcraft.items.SnekEggItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ReticRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ReticMod.MODID);
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ReticMod.MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ReticMod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ReticMod.MODID);

    public static final RegistryObject<EntityType<ReticulatedPythonEntity>> RETIC = ENTITIES.register("reticulated_python",
            () -> EntityType.Builder.<ReticulatedPythonEntity>of(ReticulatedPythonEntity::new, MobCategory.CREATURE)
                    .sized(1.0f, 0.5f)
                    .clientTrackingRange(8)
                    .build(new ResourceLocation(ReticMod.MODID, "reticulated_python").toString()));

    public static final RegistryObject<Block> RET_EGG = BLOCKS.register("reticulated_python_egg",
            () -> new ReticEggBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.SAND)
                    .strength(0.5f)
                    .sound(SoundType.METAL)
                    .randomTicks()
                    .noOcclusion()));

    // Snekcraft's own egg block entity type only accepts Snekcraft's egg block,
    // so the retic egg gets its own type (still the same SnakeEggBlockEntity class).
    public static final RegistryObject<BlockEntityType<SnakeEggBlockEntity>> RET_EGG_BE = BLOCK_ENTITIES.register("reticulated_python_egg",
            () -> BlockEntityType.Builder.<SnakeEggBlockEntity>of(
                    (pos, state) -> new SnakeEggBlockEntity(ReticRegistry.RET_EGG_BE.get(), pos, state),
                    RET_EGG.get()).build(null));

    public static final RegistryObject<Item> RET_EGG_ITEM = ITEMS.register("reticulated_python_egg",
            () -> new SnekEggItem(RET_EGG.get(), new Item.Properties()));

    public static final RegistryObject<Item> RETIC_SPAWN_EGG = ITEMS.register("reticulated_python_spawn_egg",
            () -> new ForgeSpawnEggItem(RETIC, 0x6b5530, 0xe0c27a, new Item.Properties()));
}
