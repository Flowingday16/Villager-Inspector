package com.villagerinspector.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VillagerGuideScreen extends Screen {
    private final Screen parent;
    private double scrollOffset = 0;

    private record ProfessionEntry(String id, Item icon, int accentColor, String badge) {}

    private static final List<ProfessionEntry> ENTRIES = List.of(
        new ProfessionEntry("farmer", Items.COMPOSTER, 0xFF8BC34A, "CF"),
        new ProfessionEntry("librarian", Items.LECTERN, 0xFF4FC3F7, "KT"),
        new ProfessionEntry("armorer", Items.BLAST_FURNACE, 0xFF90A4AE, "ZR"),
        new ProfessionEntry("weaponsmith", Items.GRINDSTONE, 0xFFCFD8DC, "SL"),
        new ProfessionEntry("toolsmith", Items.SMITHING_TABLE, 0xFF78909C, "AL"),
        new ProfessionEntry("butcher", Items.SMOKER, 0xFFE57373, "KS"),
        new ProfessionEntry("fisherman", Items.BARREL, 0xFF4DD0E1, "BL"),
        new ProfessionEntry("fletcher", Items.FLETCHING_TABLE, 0xFFFFB74D, "OK"),
        new ProfessionEntry("cartographer", Items.CARTOGRAPHY_TABLE, 0xFF81D4FA, "HR"),
        new ProfessionEntry("cleric", Items.BREWING_STAND, 0xFFBA68C8, "RH"),
        new ProfessionEntry("leatherworker", Items.CAULDRON, 0xFFA1887F, "DR"),
        new ProfessionEntry("mason", Items.STONECUTTER, 0xFFB0BEC5, "TS"),
        new ProfessionEntry("shepherd", Items.LOOM, 0xFFF06292, "CB"),
        new ProfessionEntry("special", Items.BELL, 0xFFFFD54F, "KY")
    );

    private static final Map<Item, ItemStack> STACK_CACHE = new ConcurrentHashMap<>();

    public VillagerGuideScreen(Screen parent) {
        super(Component.translatable("gui.villagerinspector.guide.title"));
        this.parent = parent;
    }

    private ItemStack tryGetStack(Item item) {
        if (this.minecraft == null || this.minecraft.level == null) {
            return null;
        }
        ItemStack cached = STACK_CACHE.get(item);
        if (cached != null) {
            return cached;
        }
        try {
            ItemStack created = new ItemStack(item);
            STACK_CACHE.put(item, created);
            return created;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static final int CARD_HEIGHT = 48;
    private static final int CARD_GAP = 6;

    @Override
    protected void init() {
        this.clearWidgets();
        int bottomY = this.height - 28;
        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.villagerinspector.config.done"), btn -> this.onClose())
                .bounds(this.width / 2 - 75, bottomY, 150, 20)
                .build()
        );
    }

    private int getMaxScroll() {
        int viewHeight = Math.max(1, (this.height - 36) - 46);
        int totalHeight = ENTRIES.size() * (CARD_HEIGHT + CARD_GAP);
        return Math.max(0, totalHeight - viewHeight + 6);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        this.scrollOffset = Math.max(0, Math.min(getMaxScroll(), this.scrollOffset - scrollY * 22));
        return true;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float deltaTicks) {
        extractor.fill(0, 0, this.width, this.height, 0xD810121A);
        extractor.centeredText(this.font, Component.translatable("gui.villagerinspector.guide.title").getString(), this.width / 2, 12, 0xFFFFFFFF);
        extractor.centeredText(this.font, Component.translatable("gui.villagerinspector.guide.subtitle").getString(), this.width / 2, 26, 0xFFAAAAAA);

        int topY = 44;
        int bottomY = this.height - 36;
        int cardWidth = Math.min(440, this.width - 36);
        int cardX = (this.width - cardWidth) / 2;

        extractor.enableScissor(0, topY, this.width, bottomY);

        int curY = topY + 4 - (int) this.scrollOffset;
        for (ProfessionEntry entry : ENTRIES) {
            if (curY + CARD_HEIGHT >= topY && curY <= bottomY) {
                extractor.fill(cardX - 1, curY - 1, cardX + cardWidth + 1, curY + CARD_HEIGHT + 1, 0xFF2D3348);
                extractor.fill(cardX, curY, cardX + cardWidth, curY + CARD_HEIGHT, 0xE0181B26);
                extractor.fill(cardX, curY, cardX + 3, curY + CARD_HEIGHT, entry.accentColor());

                extractor.fill(cardX + 8, curY + 8, cardX + 32, curY + 32, 0xFF232838);
                ItemStack stack = tryGetStack(entry.icon());
                if (stack != null) {
                    extractor.fakeItem(stack, cardX + 12, curY + 12);
                } else {
                    extractor.fill(cardX + 10, curY + 10, cardX + 30, curY + 30, (0x44 << 24) | (entry.accentColor() & 0x00FFFFFF));
                    extractor.centeredText(this.font, entry.badge(), cardX + 20, curY + 16, entry.accentColor());
                }

                String name = Component.translatable("gui.villagerinspector.guide." + entry.id() + ".name").getString();
                String station = Component.translatable("gui.villagerinspector.guide." + entry.id() + ".station").getString();
                String buys = Component.translatable("gui.villagerinspector.guide." + entry.id() + ".buys").getString();
                String sells = Component.translatable("gui.villagerinspector.guide." + entry.id() + ".sells").getString();

                int textX = cardX + 40;
                extractor.text(this.font, "§l" + name + " §7(" + station + ")", textX, curY + 6, 0xFFFFFFFF, true);
                extractor.text(this.font, "§a" + Component.translatable("gui.villagerinspector.guide.buys_label").getString() + ": §f" + buys, textX, curY + 19, 0xFFFFFFFF, true);
                extractor.text(this.font, "§b" + Component.translatable("gui.villagerinspector.guide.sells_label").getString() + ": §f" + sells, textX, curY + 32, 0xFFFFFFFF, true);
            }
            curY += CARD_HEIGHT + CARD_GAP;
        }

        extractor.disableScissor();

        int maxScroll = getMaxScroll();
        if (maxScroll > 0) {
            int trackX = cardX + cardWidth + 6;
            int trackHeight = bottomY - topY;
            int thumbHeight = Math.max(24, (int) ((double) trackHeight * trackHeight / (trackHeight + maxScroll)));
            int thumbY = topY + (int) ((this.scrollOffset / maxScroll) * (trackHeight - thumbHeight));
            extractor.fill(trackX, topY, trackX + 4, bottomY, 0x55222638);
            extractor.fill(trackX, thumbY, trackX + 4, thumbY + thumbHeight, 0xFF2ECC71);
        }

        super.extractRenderState(extractor, mouseX, mouseY, deltaTicks);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(this.parent);
        }
    }
}
