package org.example2.yyy;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;

@Mod(Yyy.MODID)
public class Yyy {
    public static final String MODID = "yyy";

    public Yyy(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, EnchantTooltipConfig.SPEC);
    }
}