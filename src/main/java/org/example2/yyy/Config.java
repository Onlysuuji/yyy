package org.example2.yyy;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Safe replacement for the old template Config class.
 *
 * The important part is that onLoad/onReload do NOT call ConfigValue#get(),
 * because that was the crash point in your log.
 */
public final class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
            .comment("Legacy example option kept only so old references keep compiling.")
            .define("logDirtBlock", true);

    public static final ModConfigSpec.IntValue MAGIC_NUMBER = BUILDER
            .comment("Legacy example option kept only so old references keep compiling.")
            .defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
            .comment("Legacy example option kept only so old references keep compiling.")
            .define("magicNumberIntroduction", "The magic number is... ");

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
            .comment("Legacy example option kept only so old references keep compiling.")
            .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), Config::validateItemName);

    public static final ModConfigSpec SPEC = BUILDER.build();

    public static boolean logDirtBlock = true;
    public static int magicNumber = 42;
    public static String magicNumberIntroduction = "The magic number is... ";
    public static Set<Item> items = Set.of();

    private Config() {
    }

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String s && BuiltInRegistries.ITEM.containsKey(ResourceLocation.tryParse(s));
    }

    @SubscribeEvent
    static void onLoad(final ModConfigEvent.Loading event) {
        // Intentionally left blank.
        // The old code crashed here by calling ConfigValue#get() too early.
    }

    @SubscribeEvent
    static void onReload(final ModConfigEvent.Reloading event) {
        // Intentionally left blank for the same reason as onLoad.
    }

    /**
     * Optional helper if you ever need to refresh the cached values later.
     */
    public static void refreshFromSpec() {
        try {
            logDirtBlock = LOG_DIRT_BLOCK.get();
            magicNumber = MAGIC_NUMBER.get();
            magicNumberIntroduction = MAGIC_NUMBER_INTRODUCTION.get();
            items = ITEM_STRINGS.get().stream()
                    .map(ResourceLocation::tryParse)
                    .filter(Objects::nonNull)
                    .map(BuiltInRegistries.ITEM::get)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(LinkedHashSet::new));
        } catch (IllegalStateException ignored) {
            // Keep safe defaults if called too early.
        }
    }
}
