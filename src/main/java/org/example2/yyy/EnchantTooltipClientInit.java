package org.example2.yyy;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

public final class EnchantTooltipClientInit {

    private EnchantTooltipClientInit() {
    }

    public static void init(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        EnchantTooltipNameCostHandler.init();
    }
}
