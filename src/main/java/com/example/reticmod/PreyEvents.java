package com.example.reticmod;

import com.example.reticmod.entity.ReticulatedPythonEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A retic swallows its prey whole: nothing is left to loot, and the snake heals a little. */
@Mod.EventBusSubscriber(modid = ReticMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PreyEvents {
    @SubscribeEvent
    public static void onPreyDrops(LivingDropsEvent event) {
        if (event.getSource().getEntity() instanceof ReticulatedPythonEntity snake) {
            LivingEntity victim = event.getEntity();
            if (ReticulatedPythonEntity.isPrey(victim)) {
                event.setCanceled(true);   // no meat, feathers, hides...
                snake.heal(4.0F);
            }
        }
    }
}
