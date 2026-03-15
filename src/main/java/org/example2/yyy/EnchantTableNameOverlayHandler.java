package org.example2.yyy;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class EnchantTableNameOverlayHandler {
    private static boolean initialized = false;

    private static final int ROW_X_OFFSET = 60;
    private static final int ROW_Y_OFFSET = 14;
    private static final int ROW_HEIGHT = 19;
    private static final int TEXT_X_OFFSET = 20;
    private static final int TEXT_Y_OFFSET = 6;
    private static final int TEXT_MAX_WIDTH = 74;
    private static final int COVER_LEFT_OFFSET = 18;
    private static final int COVER_TOP_OFFSET = 1;
    private static final int COVER_RIGHT_OFFSET = 92;
    private static final int COVER_BOTTOM_OFFSET = 18;
    private static final int COVER_COLOR = 0xD0201E14;
    private static final int TEXT_COLOR = 0xFFF0E2AA;

    private EnchantTableNameOverlayHandler() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        NeoForge.EVENT_BUS.addListener(EnchantTableNameOverlayHandler::onRenderForeground);
    }

    private static void onRenderForeground(ContainerScreenEvent.Render.Foreground event) {
        if (!EnchantTooltipConfig.REPLACE_TABLE_TEXT.get()) {
            return;
        }
        if (!(event.getContainerScreen() instanceof EnchantmentScreen screen)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }

        EnchantmentMenu menu = screen.getMenu();
        Registry<Enchantment> enchantmentRegistry = mc.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        GuiGraphics graphics = event.getGuiGraphics();
        Font font = mc.font;
        int left = screen.getGuiLeft();
        int top = screen.getGuiTop();

        for (int i = 0; i < 3; i++) {
            int cost = menu.costs[i];
            if (cost <= 0) {
                continue;
            }

            int rowX = left + ROW_X_OFFSET;
            int rowY = top + ROW_Y_OFFSET + ROW_HEIGHT * i;

            int clueId = menu.enchantClue[i];
            int clueLevel = menu.levelClue[i];
            Component text = Component.literal("---");
            if (clueId >= 0 && clueLevel > 0) {
                Enchantment enchantment = enchantmentRegistry.byId(clueId);
                if (enchantment != null) {
                    text = EnchantTooltipNameCostHandler.formatEnchantment(enchantment, clueLevel);
                }
            }

            graphics.fill(rowX + COVER_LEFT_OFFSET, rowY + COVER_TOP_OFFSET, rowX + COVER_RIGHT_OFFSET, rowY + COVER_BOTTOM_OFFSET, COVER_COLOR);
            drawScaledText(graphics, font, text, rowX + TEXT_X_OFFSET, rowY + TEXT_Y_OFFSET, TEXT_MAX_WIDTH, TEXT_COLOR);
        }
    }

    private static void drawScaledText(GuiGraphics graphics, Font font, Component text, int x, int y, int maxWidth, int color) {
        int actualWidth = font.width(text);
        if (actualWidth <= 0) {
            return;
        }

        float scale = actualWidth > maxWidth ? (float) maxWidth / (float) actualWidth : 1.0F;
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0.0F);
        graphics.pose().scale(scale, scale, 1.0F);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }
}
