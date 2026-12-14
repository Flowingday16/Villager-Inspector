package com.villagerinspector.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.villagerinspector.VillagerInspectorClient;
import com.villagerinspector.config.ModConfig;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class VillagerConfigScreen extends Screen {
    private final Screen parent;
    private Button guideButton;
    private int activeTab = 0;
    private KeyMapping listeningKey = null;

    public VillagerConfigScreen(Screen parent) {
        super(Component.translatable("gui.villagerinspector.config.title"));
        this.parent = parent;
    }

    private static ItemStack tryCreateItemStack(Item item) {
        try {
            return new ItemStack(item);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void drawFallbackBookIcon(GuiGraphicsExtractor extractor, int x, int y) {
        extractor.fill(x + 2, y + 2, x + 13, y + 14, 0xFF6B3E1E);
        extractor.fill(x + 3, y + 3, x + 12, y + 13, 0xFF8E5428);
        extractor.fill(x + 4, y + 3, x + 13, y + 12, 0xFFF5E6C8);
        extractor.fill(x + 5, y + 5, x + 11, y + 6, 0xFF6A6A7A);
        extractor.fill(x + 5, y + 7, x + 10, y + 8, 0xFF6A6A7A);
        extractor.fill(x + 5, y + 9, x + 11, y + 10, 0xFF6A6A7A);
    }

    private List<KeyMapping> getModKeyMappings() {
        return List.of(
            VillagerInspectorClient.toggleHudKey,
            VillagerInspectorClient.highlightKey,
            VillagerInspectorClient.openGuideKey,
            VillagerInspectorClient.openConfigKey
        );
    }

    private String findConflictName(KeyMapping target) {
        if (target == null || target.isUnbound() || this.minecraft == null || this.minecraft.options == null) {
            return null;
        }
        for (KeyMapping other : this.minecraft.options.keyMappings) {
            if (other != null && other != target && !other.isUnbound() && other.same(target)) {
                return Component.translatable(other.getName()).getString();
            }
        }
        return null;
    }

    private void applyKey(KeyMapping mapping, InputConstants.Key key) {
        if (mapping == null) {
            return;
        }
        mapping.setKey(key);
        KeyMapping.resetMapping();
        if (this.minecraft != null && this.minecraft.options != null) {
            this.minecraft.options.save();
        }
    }

    @Override
    protected void init() {
        this.clearWidgets();
        this.guideButton = null;
        ModConfig config = ModConfig.get();

        int col1X = this.width / 2 - 165;
        int col2X = this.width / 2 + 5;
        int btnWidth = 160;
        int btnHeight = 20;

        Button tabGeneral = this.addRenderableWidget(
            Button.builder(Component.translatable("gui.villagerinspector.config.tab_general"), btn -> {
                this.activeTab = 0;
                this.listeningKey = null;
                this.init();
            }).bounds(col1X, 33, btnWidth, 18).build()
        );
        tabGeneral.active = (this.activeTab != 0);

        Button tabKeybinds = this.addRenderableWidget(
            Button.builder(Component.translatable("gui.villagerinspector.config.tab_keybinds"), btn -> {
                this.activeTab = 1;
                this.listeningKey = null;
                this.init();
            }).bounds(col2X, 33, btnWidth, 18).build()
        );
        tabKeybinds.active = (this.activeTab != 1);

        int bottomY = Math.max(236, this.height - 26);

        if (this.activeTab == 0) {
            int y0 = 56;
            int y1 = y0 + 22;
            int y2 = y1 + 22;
            int y3 = y2 + 22;
            int y4 = y3 + 22;
            int y5 = y4 + 22;
            int y6 = y5 + 22;
            int y7 = y6 + 22;

            this.addRenderableWidget(
                CycleButton.onOffBuilder(config.showBed).create(
                    col1X, y0, btnWidth, btnHeight,
                    Component.translatable("gui.villagerinspector.config.show_bed"),
                    (btn, val) -> { config.showBed = val; ModConfig.save(); }
                )
            );
            this.addRenderableWidget(
                CycleButton.onOffBuilder(config.showWorkstation).create(
                    col2X, y0, btnWidth, btnHeight,
                    Component.translatable("gui.villagerinspector.config.show_workstation"),
                    (btn, val) -> { config.showWorkstation = val; ModConfig.save(); }
                )
            );

            this.addRenderableWidget(
                CycleButton.onOffBuilder(config.showTrades).create(
                    col1X, y1, btnWidth, btnHeight,
                    Component.translatable("gui.villagerinspector.config.show_trades"),
                    (btn, val) -> { config.showTrades = val; ModConfig.save(); }
                )
            );
            this.addRenderableWidget(
                CycleButton.onOffBuilder(config.showBreeding).create(
                    col2X, y1, btnWidth, btnHeight,
                    Component.translatable("gui.villagerinspector.config.show_breeding"),
                    (btn, val) -> { config.showBreeding = val; ModConfig.save(); }
                )
            );

            this.addRenderableWidget(
                CycleButton.onOffBuilder(config.showHealth).create(
                    col1X, y2, btnWidth, btnHeight,
                    Component.translatable("gui.villagerinspector.config.show_health"),
                    (btn, val) -> { config.showHealth = val; ModConfig.save(); }
                )
            );
            this.addRenderableWidget(
                CycleButton.onOffBuilder(config.showIssues).create(
                    col2X, y2, btnWidth, btnHeight,
                    Component.translatable("gui.villagerinspector.config.show_issues"),
                    (btn, val) -> { config.showIssues = val; ModConfig.save(); }
                )
            );

            this.addRenderableWidget(
                CycleButton.onOffBuilder(config.showCoordinates).create(
                    col1X, y3, btnWidth, btnHeight,
                    Component.translatable("gui.villagerinspector.config.show_coordinates"),
                    (btn, val) -> { config.showCoordinates = val; ModConfig.save(); }
                )
            );
            this.addRenderableWidget(
                CycleButton.builder(ModConfig.HudPosition::getLabel, config.hudPosition)
                    .withValues(ModConfig.HudPosition.values())
                    .create(
                        col2X, y3, btnWidth, btnHeight,
                        Component.translatable("gui.villagerinspector.config.hud_position"),
                        (btn, val) -> { config.hudPosition = val; ModConfig.save(); }
                    )
            );

            this.addRenderableWidget(
                CycleButton.builder(v -> Component.literal("%" + v), config.backgroundOpacityPercent)
                    .withValues(50, 70, 85, 95, 100)
                    .create(
                        col1X, y4, btnWidth, btnHeight,
                        Component.translatable("gui.villagerinspector.config.background_opacity"),
                        (btn, val) -> { config.backgroundOpacityPercent = val; ModConfig.save(); }
                    )
            );
            this.addRenderableWidget(
                CycleButton.builder(ModConfig.PanelTheme::getLabel, config.panelTheme)
                    .withValues(ModConfig.PanelTheme.values())
                    .create(
                        col2X, y4, btnWidth, btnHeight,
                        Component.translatable("gui.villagerinspector.config.panel_theme"),
                        (btn, val) -> { config.panelTheme = val; ModConfig.save(); }
                    )
            );

            this.addRenderableWidget(
                CycleButton.builder(ModConfig.WorkstationIconMode::getLabel, config.workstationIconMode)
                    .withValues(ModConfig.WorkstationIconMode.values())
                    .create(
                        col1X, y5, btnWidth, btnHeight,
                        Component.translatable("gui.villagerinspector.config.workstation_icon"),
                        (btn, val) -> { config.workstationIconMode = val; ModConfig.save(); }
                    )
            );
            this.addRenderableWidget(
                CycleButton.builder(ModConfig.HighlightMode::getLabel, config.highlightMode)
                    .withValues(ModConfig.HighlightMode.values())
                    .create(
                        col2X, y5, btnWidth, btnHeight,
                        Component.translatable("gui.villagerinspector.config.highlight_mode"),
                        (btn, val) -> { config.highlightMode = val; ModConfig.save(); }
                    )
            );

            this.addRenderableWidget(
                CycleButton.builder(ModConfig.HighlightColor::getLabel, config.bedHighlightColor)
                    .withValues(ModConfig.HighlightColor.values())
                    .create(
                        col1X, y6, btnWidth, btnHeight,
                        Component.translatable("gui.villagerinspector.config.bed_highlight_color"),
                        (btn, val) -> { config.bedHighlightColor = val; ModConfig.save(); }
                    )
            );
            this.addRenderableWidget(
                CycleButton.builder(ModConfig.HighlightColor::getLabel, config.workstationHighlightColor)
                    .withValues(ModConfig.HighlightColor.values())
                    .create(
                        col2X, y6, btnWidth, btnHeight,
                        Component.translatable("gui.villagerinspector.config.ws_highlight_color"),
                        (btn, val) -> { config.workstationHighlightColor = val; ModConfig.save(); }
                    )
            );

            this.addRenderableWidget(
                CycleButton.onOffBuilder(config.highlightThroughWalls).create(
                    col1X, y7, btnWidth, btnHeight,
                    Component.translatable("gui.villagerinspector.config.highlight_xray"),
                    (btn, val) -> { config.highlightThroughWalls = val; ModConfig.save(); }
                )
            );

            this.guideButton = this.addRenderableWidget(
                Button.builder(
                    Component.literal("    ").append(Component.translatable("gui.villagerinspector.config.open_guide")),
                    btn -> {
                        if (this.minecraft != null) {
                            this.minecraft.setScreenAndShow(new VillagerGuideScreen(this));
                        }
                    }
                ).bounds(col2X, y7, btnWidth, btnHeight).build()
            );

            this.addRenderableWidget(
                Button.builder(Component.translatable("gui.villagerinspector.config.reset_defaults"), btn -> {
                    ModConfig.resetDefaults();
                    this.init();
                }).bounds(col1X, bottomY, btnWidth, btnHeight).build()
            );
        } else {
            List<KeyMapping> keys = getModKeyMappings();
            int startY = 74;
            int kbCol2X = this.width / 2 + 12;
            for (int i = 0; i < keys.size(); i++) {
                KeyMapping km = keys.get(i);
                if (km == null) continue;
                int rowY = startY + (i * 36);

                Component keyLabel;
                if (this.listeningKey == km) {
                    keyLabel = Component.translatable("gui.villagerinspector.config.keybinds_press");
                } else if (km.isUnbound()) {
                    keyLabel = Component.literal("§7").append(Component.translatable("gui.villagerinspector.config.keybinds_unbound"));
                } else if (findConflictName(km) != null) {
                    keyLabel = Component.literal("§c").append(km.getTranslatedKeyMessage());
                } else {
                    keyLabel = km.getTranslatedKeyMessage();
                }

                this.addRenderableWidget(
                    Button.builder(keyLabel, btn -> {
                        this.listeningKey = km;
                        this.init();
                    }).bounds(kbCol2X, rowY, 112, btnHeight).build()
                );

                Button clearBtn = this.addRenderableWidget(
                    Button.builder(Component.translatable("gui.villagerinspector.config.keybinds_clear"), btn -> {
                        this.listeningKey = null;
                        applyKey(km, InputConstants.UNKNOWN);
                        this.init();
                    }).bounds(kbCol2X + 115, rowY, 20, btnHeight).build()
                );
                clearBtn.active = !km.isUnbound();

                Button resetBtn = this.addRenderableWidget(
                    Button.builder(Component.translatable("gui.villagerinspector.config.keybinds_reset"), btn -> {
                        this.listeningKey = null;
                        applyKey(km, km.getDefaultKey());
                        this.init();
                    }).bounds(kbCol2X + 138, rowY, 22, btnHeight).build()
                );
                resetBtn.active = !km.isDefault();
            }

            this.addRenderableWidget(
                Button.builder(Component.translatable("gui.villagerinspector.config.keybinds_reset_all"), btn -> {
                    this.listeningKey = null;
                    for (KeyMapping km : getModKeyMappings()) {
                        if (km != null) {
                            km.setKey(km.getDefaultKey());
                        }
                    }
                    KeyMapping.resetMapping();
                    if (this.minecraft != null && this.minecraft.options != null) {
                        this.minecraft.options.save();
                    }
                    this.init();
                }).bounds(col1X, bottomY, btnWidth, btnHeight).build()
            );
        }

        this.addRenderableWidget(
            Button.builder(Component.translatable("gui.villagerinspector.config.done"), btn -> this.onClose())
                .bounds(col2X, bottomY, btnWidth, btnHeight).build()
        );
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (this.listeningKey != null) {
            if (event.key() == InputConstants.KEY_ESCAPE) {
                applyKey(this.listeningKey, InputConstants.UNKNOWN);
            } else {
                applyKey(this.listeningKey, InputConstants.getKey(event));
            }
            this.listeningKey = null;
            this.init();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (this.listeningKey != null) {
            applyKey(this.listeningKey, InputConstants.Type.MOUSE.getOrCreate(event.button()));
            this.listeningKey = null;
            this.init();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float deltaTicks) {
        extractor.fill(0, 0, this.width, this.height, 0xD0101018);
        extractor.centeredText(this.font, Component.translatable("gui.villagerinspector.config.title").getString(), this.width / 2, 8, 0xFFFFFFFF);
        extractor.centeredText(this.font, Component.translatable("gui.villagerinspector.config.subtitle").getString(), this.width / 2, 20, 0xFFAAAAAA);

        if (this.activeTab == 1) {
            extractor.centeredText(this.font, Component.translatable("gui.villagerinspector.config.keybinds_hint").getString(), this.width / 2, 58, 0xFFBBBBBB);

            int kbCol1X = this.width / 2 - 180;
            List<KeyMapping> keys = getModKeyMappings();
            int startY = 74;
            for (int i = 0; i < keys.size(); i++) {
                KeyMapping km = keys.get(i);
                if (km == null) continue;
                int rowY = startY + (i * 36);

                extractor.fill(kbCol1X - 4, rowY - 2, this.width / 2 + 176, rowY + 28, 0x45181C28);
                extractor.text(this.font, Component.translatable(km.getName()), kbCol1X, rowY + 2, 0xFFFFFFFF, true);

                if (km.isUnbound()) {
                    extractor.text(this.font, "§7" + Component.translatable("gui.villagerinspector.config.keybinds_unbound").getString(), kbCol1X, rowY + 14, 0xFFAAAAAA, true);
                } else {
                    String conflict = findConflictName(km);
                    if (conflict != null) {
                        if (conflict.length() > 22) {
                            conflict = conflict.substring(0, 21) + "…";
                        }
                        extractor.text(this.font, Component.translatable("gui.villagerinspector.config.keybinds_conflict", conflict).getString(), kbCol1X, rowY + 14, 0xFFFF6666, true);
                    } else {
                        extractor.text(this.font, Component.translatable("gui.villagerinspector.config.keybinds_ok").getString(), kbCol1X, rowY + 14, 0xFF66FF88, true);
                    }
                }
            }
        }

        super.extractRenderState(extractor, mouseX, mouseY, deltaTicks);

        if (this.activeTab == 0 && this.guideButton != null) {
            int ix = this.guideButton.getX() + 4;
            int iy = this.guideButton.getY() + 2;
            ItemStack bookStack = (this.minecraft != null && this.minecraft.level != null) ? tryCreateItemStack(Items.WRITABLE_BOOK) : null;
            if (bookStack != null) {
                extractor.fakeItem(bookStack, ix, iy);
            } else {
                drawFallbackBookIcon(extractor, ix, iy);
            }
        }
    }

    @Override
    public void onClose() {
        ModConfig.save();
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(this.parent);
        }
    }
}
