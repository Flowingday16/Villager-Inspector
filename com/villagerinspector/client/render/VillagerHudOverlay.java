package com.villagerinspector.client.render;

import com.villagerinspector.client.VillagerClientCache;
import com.villagerinspector.config.ModConfig;
import com.villagerinspector.data.VillagerIssue;
import com.villagerinspector.data.VillagerStatusData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VillagerHudOverlay {
    private static final Map<Item, ItemStack> STACK_CACHE = new ConcurrentHashMap<>();

    private static final Map<String, Item> PROFESSION_ITEMS = Map.ofEntries(
        Map.entry("armorer", Items.BLAST_FURNACE),
        Map.entry("butcher", Items.SMOKER),
        Map.entry("cartographer", Items.CARTOGRAPHY_TABLE),
        Map.entry("cleric", Items.BREWING_STAND),
        Map.entry("farmer", Items.COMPOSTER),
        Map.entry("fisherman", Items.BARREL),
        Map.entry("fletcher", Items.FLETCHING_TABLE),
        Map.entry("leatherworker", Items.CAULDRON),
        Map.entry("librarian", Items.LECTERN),
        Map.entry("mason", Items.STONECUTTER),
        Map.entry("shepherd", Items.LOOM),
        Map.entry("toolsmith", Items.SMITHING_TABLE),
        Map.entry("weaponsmith", Items.GRINDSTONE),
        Map.entry("none", Items.BELL),
        Map.entry("nitwit", Items.CRAFTING_TABLE)
    );

    private static ItemStack getCachedStack(Item item) {
        ItemStack cached = STACK_CACHE.get(item);
        if (cached != null) {
            return cached;
        }
        try {
            ItemStack created = new ItemStack(item);
            STACK_CACHE.put(item, created);
            return created;
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }

    private static ItemStack getWorkstationItem(VillagerStatusData data, ModConfig config) {
        Item item = switch (config.workstationIconMode) {
            case LECTERN -> Items.LECTERN;
            case CRAFTING_TABLE -> Items.CRAFTING_TABLE;
            case SMITHING_TABLE -> Items.SMITHING_TABLE;
            case ANVIL -> Items.ANVIL;
            case BARREL -> Items.BARREL;
            case BELL -> Items.BELL;
            default -> data.isBaby() ? Items.BELL : PROFESSION_ITEMS.getOrDefault(data.getProfessionId(), Items.CRAFTING_TABLE);
        };
        return getCachedStack(item);
    }

    public static void render(GuiGraphicsExtractor extractor, float tickDelta) {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null || client.font == null || client.level == null) {
            return;
        }

        VillagerStatusData data = VillagerClientCache.getCurrentStatus();
        if (data == null) {
            return;
        }

        ModConfig config = ModConfig.get();
        Font font = client.font;
        int screenWidth = extractor.guiWidth();
        int screenHeight = extractor.guiHeight();

        ItemStack workstationItem = getWorkstationItem(data, config);
        ItemStack headerProfessionItem = getCachedStack(
            data.isBaby() ? Items.BELL : PROFESSION_ITEMS.getOrDefault(data.getProfessionId(), Items.CRAFTING_TABLE)
        );
        ItemStack bedItem = getCachedStack(Items.BED.red());
        ItemStack tradeItem = getCachedStack(Items.EMERALD);
        ItemStack foodItem = getCachedStack(Items.BREAD);

        String statusSymbol = data.getOverallStatus().getSymbol();
        String title = data.getOverallStatus().getColorCode() + statusSymbol + " §f" + data.getProfessionName();
        if (data.isBaby()) {
            title += " §f" + Component.translatable("hud.villagerinspector.baby").getString();
        } else if (data.getLevel() > 0 && !data.isNoneOrNitwit()) {
            title += " §f" + Component.translatable("hud.villagerinspector.level", data.getLevel()).getString();
        }
        if (VillagerHighlightRenderer.isHighlighted(data.getEntityId())) {
            title += " §b[★]";
        }

        String healthText = "";
        int healthWidth = 0;
        if (config.showHealth) {
            float ratio = data.getHealth() / Math.max(data.getMaxHealth(), 1.0f);
            String hpColor = ratio > 0.70f ? "§a" : (ratio > 0.40f ? "§e" : "§c");
            healthText = String.format("§c❤ %s%.0f§7/%.0f", hpColor, data.getHealth(), data.getMaxHealth());
            healthWidth = font.width(healthText);
        }

        BlockPos vPos = data.getVillagerPos();

        String bedFullString = "";
        if (config.showBed) {
            String bedText;
            if (data.hasBed() && data.getBedPos() != null && config.showCoordinates) {
                int dist = (int) Math.sqrt(data.getBedPos().distSqr(vPos));
                bedText = "§a" + data.getBedPos().getX() + "," + data.getBedPos().getY() + "," + data.getBedPos().getZ() + " §7(" + dist + "m)";
            } else if (data.hasBed()) {
                bedText = "§a" + Component.translatable("hud.villagerinspector.bed.linked").getString();
            } else {
                bedText = "§c" + Component.translatable("hud.villagerinspector.bed.none").getString();
            }
            bedFullString = "§7" + Component.translatable("hud.villagerinspector.bed").getString() + ": " + bedText;
        }

        String wsFullString = "";
        if (config.showWorkstation) {
            String wsText;
            if (data.isBaby()) {
                wsText = "§7" + Component.translatable("hud.villagerinspector.workstation.baby").getString();
            } else if (data.isNitwit()) {
                wsText = "§7" + Component.translatable("hud.villagerinspector.workstation.not_needed").getString();
            } else if (data.isNoneOrNitwit()) {
                wsText = "§7" + Component.translatable("hud.villagerinspector.workstation.unemployed").getString();
            } else if (data.getWorkstationPos() != null && config.showCoordinates) {
                int dist = (int) Math.sqrt(data.getWorkstationPos().distSqr(vPos));
                wsText = "§a" + data.getWorkstationPos().getX() + "," + data.getWorkstationPos().getY() + "," + data.getWorkstationPos().getZ() + " §7(" + dist + "m)";
            } else if (data.hasWorkstation()) {
                wsText = "§e" + Component.translatable("hud.villagerinspector.workstation.linked_far").getString();
            } else {
                wsText = "§c" + Component.translatable("hud.villagerinspector.workstation.none").getString();
            }
            wsFullString = "§7" + Component.translatable("hud.villagerinspector.workstation").getString() + ": " + wsText;
        }

        String tradeFullString = "";
        if (config.showTrades) {
            String tradeText;
            if (data.isBaby() || data.isNoneOrNitwit()) {
                tradeText = "§7" + Component.translatable("hud.villagerinspector.trades.none").getString();
            } else if (!data.areTradesKnown()) {
                tradeText = "§e" + Component.translatable("hud.villagerinspector.trades.unknown").getString();
            } else if (data.getTotalTradesCount() == 0) {
                tradeText = "§7" + Component.translatable("hud.villagerinspector.trades.none").getString();
            } else if (data.getLockedTradesCount() > 0) {
                tradeText = "§e" + Component.translatable("hud.villagerinspector.trades.active", (data.getTotalTradesCount() - data.getLockedTradesCount()), data.getTotalTradesCount()).getString();
            } else {
                tradeText = "§a" + Component.translatable("hud.villagerinspector.trades.ready", data.getTotalTradesCount(), data.getTotalTradesCount()).getString();
            }
            tradeFullString = "§7" + Component.translatable("hud.villagerinspector.trades").getString() + ": " + tradeText;
        }

        String breedFullString = "";
        if (config.showBreeding) {
            String breedText;
            if (data.isBaby()) {
                if (data.hasServerData()) {
                    breedText = "§b" + Component.translatable("hud.villagerinspector.breeding.growth", Math.abs(data.getAgeTicks()) / 20).getString();
                } else {
                    breedText = "§b" + Component.translatable("hud.villagerinspector.breeding.baby").getString();
                }
            } else if (!data.hasServerData()) {
                breedText = "§7" + Component.translatable("hud.villagerinspector.breeding.unknown").getString();
            } else if (data.canBreed()) {
                breedText = "§a" + Component.translatable("hud.villagerinspector.breeding.ready", data.getFoodPoints()).getString();
            } else {
                breedText = "§e" + Component.translatable("hud.villagerinspector.breeding.food", data.getFoodPoints()).getString();
            }
            breedFullString = "§7" + Component.translatable("hud.villagerinspector.breeding").getString() + ": " + breedText;
        }

        int col1Width = Math.max(
            config.showBed ? font.width(bedFullString) : 0,
            config.showTrades ? font.width(tradeFullString) : 0
        );

        int col2Width = Math.max(
            config.showWorkstation ? font.width(wsFullString) : 0,
            config.showBreeding ? font.width(breedFullString) : 0
        );

        boolean hasCol1 = config.showBed || config.showTrades;
        boolean hasCol2 = config.showWorkstation || config.showBreeding;
        boolean hasRow1 = config.showBed || config.showWorkstation;
        boolean hasRow2 = config.showTrades || config.showBreeding;
        boolean hasIssues = config.showIssues && !data.getIssues().isEmpty();

        int contentWidth = 0;
        int col2Offset = 0;
        if (hasCol1 && hasCol2) {
            col2Offset = 26 + col1Width + 16;
            contentWidth = col2Offset + 20 + col2Width + 10;
        } else if (hasCol1) {
            contentWidth = 26 + col1Width + 10;
        } else if (hasCol2) {
            contentWidth = 26 + col2Width + 10;
        }

        int headerWidth = 22 + font.width(title) + (config.showHealth ? healthWidth + 26 : 18);
        int boxWidth = Math.max(264, Math.max(headerWidth, contentWidth));

        if (hasIssues) {
            for (VillagerIssue issue : data.getIssues()) {
                boxWidth = Math.max(boxWidth, font.width(issue.getFormatted()) + 20);
            }
        }

        int totalHeight = 20;
        if (hasRow1) totalHeight += 20;
        if (hasRow2) totalHeight += 20;
        if (hasIssues) totalHeight += 6 + (data.getIssues().size() * 11);
        totalHeight += 5;

        int x;
        int y;

        switch (config.hudPosition) {
            case TOP_LEFT -> {
                x = 10;
                y = 10;
            }
            case TOP_RIGHT -> {
                x = screenWidth - boxWidth - 10;
                y = 10;
            }
            case ABOVE_CROSSHAIR -> {
                x = (screenWidth - boxWidth) / 2;
                y = Math.max(8, (screenHeight / 2) - totalHeight - 24);
            }
            default -> {
                x = (screenWidth - boxWidth) / 2;
                y = 8;
            }
        }

        int alpha = (int) (255 * (Math.max(20, Math.min(100, config.backgroundOpacityPercent)) / 100.0f));
        int bgFill = (alpha << 24) | 0x111218;

        int borderColor;
        int headerBg;
        if (config.panelTheme == ModConfig.PanelTheme.STATUS_DYNAMIC) {
            borderColor = data.getOverallStatus().getTextColor();
            headerBg = data.getOverallStatus().getBackgroundColor();
        } else {
            borderColor = config.panelTheme.getBorderColor();
            headerBg = config.panelTheme.getHeaderBgColor();
        }

        extractor.fill(x - 1, y - 1, x + boxWidth + 1, y + totalHeight + 1, borderColor);
        extractor.fill(x, y, x + boxWidth, y + totalHeight, bgFill);

        extractor.fill(x, y, x + boxWidth, y + 18, headerBg);
        extractor.fill(x, y + 18, x + boxWidth, y + 19, (0x66 << 24) | (borderColor & 0x00FFFFFF));

        if (!headerProfessionItem.isEmpty()) {
            extractor.fakeItem(headerProfessionItem, x + 4, y + 1);
        }
        extractor.text(font, title, x + 23, y + 5, 0xFFFFFFFF, true);
        if (config.showHealth) {
            extractor.text(font, healthText, x + boxWidth - healthWidth - 7, y + 5, 0xFFFFFFFF, true);
        }

        int currentContentY = y + 22;

        if (hasRow1) {
            if (config.showBed) {
                if (!bedItem.isEmpty()) {
                    extractor.fakeItem(bedItem, x + 6, currentContentY);
                }
                extractor.text(font, bedFullString, x + 26, currentContentY + 4, 0xFFE0E0E0, true);
            }
            if (config.showWorkstation) {
                int wsX = hasCol1 ? (x + col2Offset) : (x + 6);
                if (!workstationItem.isEmpty()) {
                    extractor.fakeItem(workstationItem, wsX, currentContentY);
                }
                extractor.text(font, wsFullString, wsX + 20, currentContentY + 4, 0xFFE0E0E0, true);
            }
            currentContentY += 20;
        }

        if (hasRow2) {
            if (config.showTrades) {
                if (!tradeItem.isEmpty()) {
                    extractor.fakeItem(tradeItem, x + 6, currentContentY);
                }
                extractor.text(font, tradeFullString, x + 26, currentContentY + 4, 0xFFE0E0E0, true);
            }
            if (config.showBreeding) {
                int brX = hasCol1 ? (x + col2Offset) : (x + 6);
                if (!foodItem.isEmpty()) {
                    extractor.fakeItem(foodItem, brX, currentContentY);
                }
                extractor.text(font, breedFullString, brX + 20, currentContentY + 4, 0xFFE0E0E0, true);
            }
            currentContentY += 20;
        }

        if (hasIssues) {
            int sepY = currentContentY;
            extractor.fill(x + 6, sepY, x + boxWidth - 6, sepY + 1, 0xFF3A3A4A);

            int curIssueY = sepY + 4;
            for (VillagerIssue issue : data.getIssues()) {
                extractor.text(font, issue.getFormatted(), x + 7, curIssueY, issue.getSeverity().getColor(), true);
                curIssueY += 11;
            }
        }
    }
}
