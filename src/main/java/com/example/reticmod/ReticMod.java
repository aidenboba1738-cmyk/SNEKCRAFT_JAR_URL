package com.example.reticmod;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ReticMod.MODID)
public class ReticMod {
    public static final String MODID = "reticmod";

    public ReticMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ReticRegistry.ENTITIES.register(bus);
        ReticRegistry.BLOCKS.register(bus);
        ReticRegistry.ITEMS.register(bus);
        ReticRegistry.BLOCK_ENTITIES.register(bus);
    }
}
