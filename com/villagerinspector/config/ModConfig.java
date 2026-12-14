package com.villagerinspector.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("villagerinspector.json");
    private static ModConfig INSTANCE = null;

    public enum HudPosition {
        TOP_CENTER("gui.villagerinspector.config.hud_position.top_center"),
        TOP_LEFT("gui.villagerinspector.config.hud_position.top_left"),
        TOP_RIGHT("gui.villagerinspector.config.hud_position.top_right"),
        ABOVE_CROSSHAIR("gui.villagerinspector.config.hud_position.above_crosshair");

        private final String translationKey;

        HudPosition(String translationKey) {
            this.translationKey = translationKey;
        }

        public Component getLabel() {
            return Component.translatable(translationKey);
        }
    }

    public enum PanelTheme {
        EMERALD("gui.villagerinspector.config.theme.emerald", 0xFF2ECC71, 0x452ECC71),
        GOLD("gui.villagerinspector.config.theme.gold", 0xFFF1C40F, 0x45F1C40F),
        DIAMOND("gui.villagerinspector.config.theme.diamond", 0xFF00D2D3, 0x4500D2D3),
        AMETHYST("gui.villagerinspector.config.theme.amethyst", 0xFF9B59B6, 0x459B59B6),
        REDSTONE("gui.villagerinspector.config.theme.redstone", 0xFFE74C3C, 0x45E74C3C),
        LAPIS("gui.villagerinspector.config.theme.lapis", 0xFF3498DB, 0x453498DB),
        COPPER("gui.villagerinspector.config.theme.copper", 0xFFE67E22, 0x45E67E22),
        NETHERITE("gui.villagerinspector.config.theme.netherite", 0xFF7F8C8D, 0x4534495E),
        WHITE("gui.villagerinspector.config.theme.white", 0xFFECF0F1, 0x45FFFFFF),
        STATUS_DYNAMIC("gui.villagerinspector.config.theme.status_dynamic", 0xFF2ECC71, 0x4000AA00);

        private final String translationKey;
        private final int borderColor;
        private final int headerBgColor;

        PanelTheme(String translationKey, int borderColor, int headerBgColor) {
            this.translationKey = translationKey;
            this.borderColor = borderColor;
            this.headerBgColor = headerBgColor;
        }

        public Component getLabel() {
            return Component.translatable(translationKey);
        }

        public int getBorderColor() {
            return borderColor;
        }

        public int getHeaderBgColor() {
            return headerBgColor;
        }
    }

    public enum WorkstationIconMode {
        AUTO("gui.villagerinspector.config.ws_icon.auto"),
        LECTERN("gui.villagerinspector.config.ws_icon.lectern"),
        CRAFTING_TABLE("gui.villagerinspector.config.ws_icon.crafting_table"),
        SMITHING_TABLE("gui.villagerinspector.config.ws_icon.smithing_table"),
        ANVIL("gui.villagerinspector.config.ws_icon.anvil"),
        BARREL("gui.villagerinspector.config.ws_icon.barrel"),
        BELL("gui.villagerinspector.config.ws_icon.bell");

        private final String translationKey;

        WorkstationIconMode(String translationKey) {
            this.translationKey = translationKey;
        }

        public Component getLabel() {
            return Component.translatable(translationKey);
        }
    }

    public enum HighlightMode {
        MANUAL_TOGGLE("gui.villagerinspector.config.highlight_mode.manual"),
        AUTO_WHILE_LOOKING("gui.villagerinspector.config.highlight_mode.auto"),
        OFF("gui.villagerinspector.config.highlight_mode.off");

        private final String translationKey;

        HighlightMode(String translationKey) {
            this.translationKey = translationKey;
        }

        public Component getLabel() {
            return Component.translatable(translationKey);
        }
    }

    public enum HighlightColor {
        CYAN("gui.villagerinspector.config.hl_color.cyan", 0xFF00E5FF, 0x4500E5FF),
        BLUE("gui.villagerinspector.config.hl_color.blue", 0xFF3498DB, 0x453498DB),
        LIME("gui.villagerinspector.config.hl_color.lime", 0xFF2ECC71, 0x452ECC71),
        GOLD("gui.villagerinspector.config.hl_color.gold", 0xFFFFB300, 0x45FFB300),
        RED("gui.villagerinspector.config.hl_color.red", 0xFFFF4444, 0x45FF4444),
        MAGENTA("gui.villagerinspector.config.hl_color.magenta", 0xFFE056FD, 0x45E056FD),
        WHITE("gui.villagerinspector.config.hl_color.white", 0xFFFFFFFF, 0x40FFFFFF);

        private final String translationKey;
        private final int strokeColor;
        private final int fillColor;

        HighlightColor(String translationKey, int strokeColor, int fillColor) {
            this.translationKey = translationKey;
            this.strokeColor = strokeColor;
            this.fillColor = fillColor;
        }

        public Component getLabel() {
            return Component.translatable(translationKey);
        }

        public int getStrokeColor() {
            return strokeColor;
        }

        public int getFillColor() {
            return fillColor;
        }
    }

    public boolean showBed = true;
    public boolean showWorkstation = true;
    public boolean showTrades = true;
    public boolean showBreeding = true;
    public boolean showHealth = true;
    public boolean showIssues = true;
    public boolean showCoordinates = true;
    public HudPosition hudPosition = HudPosition.TOP_CENTER;
    public PanelTheme panelTheme = PanelTheme.EMERALD;
    public WorkstationIconMode workstationIconMode = WorkstationIconMode.AUTO;
    public HighlightMode highlightMode = HighlightMode.MANUAL_TOGGLE;
    public HighlightColor bedHighlightColor = HighlightColor.CYAN;
    public HighlightColor workstationHighlightColor = HighlightColor.GOLD;
    public boolean highlightThroughWalls = true;
    public int backgroundOpacityPercent = 90;

    public static ModConfig get() {
        if (INSTANCE == null) {
            load();
        }
        return INSTANCE;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                INSTANCE = GSON.fromJson(reader, ModConfig.class);
                if (INSTANCE != null) {
                    if (INSTANCE.hudPosition == null) {
                        INSTANCE.hudPosition = HudPosition.TOP_CENTER;
                    }
                    if (INSTANCE.panelTheme == null) {
                        INSTANCE.panelTheme = PanelTheme.EMERALD;
                    }
                    if (INSTANCE.workstationIconMode == null) {
                        INSTANCE.workstationIconMode = WorkstationIconMode.AUTO;
                    }
                    if (INSTANCE.highlightMode == null) {
                        INSTANCE.highlightMode = HighlightMode.MANUAL_TOGGLE;
                    }
                    if (INSTANCE.bedHighlightColor == null) {
                        INSTANCE.bedHighlightColor = HighlightColor.CYAN;
                    }
                    if (INSTANCE.workstationHighlightColor == null) {
                        INSTANCE.workstationHighlightColor = HighlightColor.GOLD;
                    }
                    return;
                }
            } catch (Throwable ignored) {
            }
        }
        INSTANCE = new ModConfig();
        save();
    }

    public static void save() {
        if (INSTANCE == null) {
            INSTANCE = new ModConfig();
        }
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void resetDefaults() {
        INSTANCE = new ModConfig();
        save();
    }
}
