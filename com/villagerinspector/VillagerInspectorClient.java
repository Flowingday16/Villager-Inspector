package com.villagerinspector;

import com.mojang.blaze3d.platform.InputConstants;
import com.villagerinspector.client.RaycastHelper;
import com.villagerinspector.client.VillagerClientCache;
import com.villagerinspector.client.gui.VillagerConfigScreen;
import com.villagerinspector.client.gui.VillagerGuideScreen;
import com.villagerinspector.client.render.VillagerHighlightRenderer;
import com.villagerinspector.config.ModConfig;
import com.villagerinspector.data.VillagerStatusData;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.inventory.MerchantMenu;

public class VillagerInspectorClient implements ClientModInitializer {
    public static KeyMapping toggleHudKey;
    public static KeyMapping highlightKey;
    public static KeyMapping openGuideKey;
    public static KeyMapping openConfigKey;
    private static boolean isHudEnabled = true;
    private static int lastInteractedVillagerId = -1;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        toggleHudKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.villagerinspector.toggle",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_V,
            KeyMapping.Category.MISC
        ));

        highlightKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.villagerinspector.highlight",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_H,
            KeyMapping.Category.MISC
        ));

        openGuideKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.villagerinspector.guide",
            InputConstants.Type.KEYBOARD,
            InputConstants.KEY_G,
            KeyMapping.Category.MISC
        ));

        openConfigKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.villagerinspector.config",
            InputConstants.Type.KEYBOARD,
            InputConstants.UNKNOWN.getValue(),
            KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            try {
                while (toggleHudKey.consumeClick()) {
                    isHudEnabled = !isHudEnabled;
                    if (client.player != null) {
                        String stateText = isHudEnabled ?
                            "§a" + Component.translatable("hud.villagerinspector.toggle.on").getString() :
                            "§c" + Component.translatable("hud.villagerinspector.toggle.off").getString();
                        client.player.sendOverlayMessage(
                            Component.translatable("hud.villagerinspector.toggle.msg", stateText)
                        );
                    }
                }

                while (highlightKey.consumeClick()) {
                    if (client.player != null) {
                        VillagerStatusData status = VillagerClientCache.getCurrentStatus();
                        int res = VillagerHighlightRenderer.toggleHighlight(status);
                        if (res == 1) {
                            client.player.sendOverlayMessage(
                                Component.translatable("hud.villagerinspector.highlight.on")
                            );
                        } else if (res == 0) {
                            client.player.sendOverlayMessage(
                                Component.translatable("hud.villagerinspector.highlight.off")
                            );
                        } else if (res == -2) {
                            client.player.sendOverlayMessage(
                                Component.translatable("hud.villagerinspector.highlight.none")
                            );
                        } else {
                            client.player.sendOverlayMessage(
                                Component.translatable("hud.villagerinspector.highlight.no_target")
                            );
                        }
                    }
                }

                while (openGuideKey.consumeClick()) {
                    client.setScreenAndShow(new VillagerGuideScreen(client.gui.screen()));
                }

                while (openConfigKey.consumeClick()) {
                    client.setScreenAndShow(new VillagerConfigScreen(client.gui.screen()));
                }

                if (client.level == null || client.player == null) {
                    lastInteractedVillagerId = -1;
                    VillagerClientCache.clear();
                    return;
                }

                if (client.crosshairPickEntity instanceof Villager pickedVillager && pickedVillager.isAlive()) {
                    lastInteractedVillagerId = pickedVillager.getId();
                }

                if (client.player.containerMenu instanceof MerchantMenu merchantMenu && lastInteractedVillagerId != -1) {
                    VillagerClientCache.cacheMerchantOffers(lastInteractedVillagerId, merchantMenu.getOffers());
                }

                if (!isHudEnabled) {
                    return;
                }

                Villager villager = RaycastHelper.getTargetedVillager(client, 10.0);
                if (villager != null) {
                    lastInteractedVillagerId = villager.getId();
                    VillagerClientCache.setTargetedVillager(client, villager);
                }
            } catch (Throwable ignored) {
            }
        });
    }

    public static boolean isHudEnabled() {
        return isHudEnabled;
    }
}
