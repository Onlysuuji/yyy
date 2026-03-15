package org.example2.yyy;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class EnchantTooltipConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    static {
        BUILDER.push("enchant_tooltip");
    }

    public static final ModConfigSpec.BooleanValue ENABLED = BUILDER
            .comment("Show enchant clues in item tooltips while the enchanting table screen is open.")
            .translation("config.yyy.enchant_tooltip.enabled")
            .define("enabled", true);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private EnchantTooltipConfig() {
    }
}
