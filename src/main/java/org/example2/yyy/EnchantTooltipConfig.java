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

    public static final ModConfigSpec.BooleanValue REPLACE_TABLE_TEXT = BUILDER
            .comment("Replace the enchanting table's random glyph text with the actual enchantment clue names.")
            .translation("config.yyy.enchant_table_text.enabled")
            .define("replace_table_text", true);

    static {
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    private EnchantTooltipConfig() {
    }
}
