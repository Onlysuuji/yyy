package org.example2.yyy;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

/**
 * Enchantment table tooltip helper for NeoForge 1.21.1.
 *
 * While the enchantment table screen is open, this appends lines like:
 * 11 Protection II
 * 18 Sharpness III
 * 30 Unbreaking III
 *
 * to the tooltip of the item currently placed in the enchantment slot.
 */
public final class EnchantTooltipNameCostHandler {

    private static boolean registered = false;

    private EnchantTooltipNameCostHandler() {
    }

    public static void init() {
        if (registered) {
            return;
        }
        registered = true;
        NeoForge.EVENT_BUS.addListener(EnchantTooltipNameCostHandler::onTooltip);
    }

    private static void onTooltip(ItemTooltipEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        if (!(mc.screen instanceof EnchantmentScreen)) {
            return;
        }

        if (!(mc.player.containerMenu instanceof EnchantmentMenu menu)) {
            return;
        }

        ItemStack hovered = event.getItemStack();
        if (hovered.isEmpty() || !hovered.isEnchantable()) {
            return;
        }

        ItemStack tableStack = menu.getSlot(0).getItem();
        if (tableStack.isEmpty()) {
            return;
        }

        // Avoid showing the table clue lines on unrelated enchantable items.
        if (!ItemStack.isSameItemSameComponents(hovered, tableStack)) {
            return;
        }

        List<Component> tooltip = event.getToolTip();
        RegistryAccess registryAccess = mc.level.registryAccess();

        tooltip.add(Component.empty());
        tooltip.add(Component.literal("Enchant clues").withStyle(ChatFormatting.GOLD));

        for (int i = 0; i < 3; i++) {
            int cost = menu.costs[i];
            int clueId = menu.enchantClue[i];
            int clueLevel = menu.levelClue[i];

            if (cost <= 0) {
                continue;
            }

            MutableComponent line = Component.empty()
                    .append(Component.literal(String.valueOf(cost)).withStyle(ChatFormatting.GREEN))
                    .append(CommonComponents.SPACE);

            if (clueId < 0 || clueLevel <= 0) {
                line.append(Component.literal("---").withStyle(ChatFormatting.DARK_GRAY));
                tooltip.add(line);
                continue;
            }

            Enchantment enchantment = registryAccess.registryOrThrow(Registries.ENCHANTMENT).byId(clueId);
            if (enchantment == null) {
                line.append(Component.literal("unknown").withStyle(ChatFormatting.GRAY));
                tooltip.add(line);
                continue;
            }

            line.append(buildEnchantmentName(enchantment, clueLevel));
            tooltip.add(line);
        }
    }

    private static Component buildEnchantmentName(Enchantment enchantment, int level) {
        MutableComponent name = enchantment.description().copy();

        // Match the usual enchanting-table style: include the roman numeral when needed.
        if (level > 1 || enchantment.getMaxLevel() > 1) {
            name.append(CommonComponents.SPACE)
                .append(Component.translatable("enchantment.level." + level));
        }

        return name;
    }
}
