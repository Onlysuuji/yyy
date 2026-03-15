package org.example2.yyy;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

public final class EnchantTooltipNameCostHandler {
    private static boolean initialized = false;

    private EnchantTooltipNameCostHandler() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        NeoForge.EVENT_BUS.addListener(EnchantTooltipNameCostHandler::onTooltip);
    }

    private static void onTooltip(ItemTooltipEvent event) {
        if (!EnchantTooltipConfig.ENABLED.get()) {
            return;
        }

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

        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !stack.isEnchantable()) {
            return;
        }

        Registry<Enchantment> enchantmentRegistry = mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        List<Component> tip = event.getToolTip();

        tip.add(Component.empty());
        tip.add(Component.translatable("tooltip.yyy.enchant_clues").withStyle(ChatFormatting.GOLD));

        boolean addedAny = false;
        for (int i = 0; i < 3; i++) {
            int cost = menu.costs[i];
            if (cost <= 0) {
                continue;
            }

            int clueId = menu.enchantClue[i];
            int clueLevel = menu.levelClue[i];

            Component line;
            if (clueId < 0 || clueLevel <= 0) {
                line = Component.literal(cost + ": ---").withStyle(ChatFormatting.GRAY);
            } else {
                Enchantment enchantment = enchantmentRegistry.byId(clueId);
                if (enchantment == null) {
                    line = Component.literal(cost + ": unknown").withStyle(ChatFormatting.GRAY);
                } else {
                    line = Component.literal(cost + ": ").append(formatEnchantment(enchantment, clueLevel));
                }
            }

            tip.add(line);
            addedAny = true;
        }

        if (!addedAny) {
            tip.remove(tip.size() - 1);
            tip.remove(tip.size() - 1);
        }
    }

    private static Component formatEnchantment(Enchantment enchantment, int level) {
        MutableComponent base = enchantment.description().copy();
        if (level > 0) {
            return base.append(" ").append(Component.translatable("enchantment.level." + level));
        }
        return base;
    }
}
