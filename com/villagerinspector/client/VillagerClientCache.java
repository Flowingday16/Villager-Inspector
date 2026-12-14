package com.villagerinspector.client;

import com.villagerinspector.client.render.VillagerHighlightRenderer;
import com.villagerinspector.data.VillagerStatusData;
import com.villagerinspector.diagnosis.VillagerDiagnosisEngine;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class VillagerClientCache {
    private static volatile VillagerStatusData currentStatus = null;
    private static volatile long lastSeenTimestamp = 0;
    private static volatile int lastDiagnosedEntityId = -1;
    private static volatile long lastDiagnoseTime = 0;
    private static final long FADE_TIMEOUT_MS = 600;
    private static final long DIAGNOSE_INTERVAL_MS = 250;
    private static final AtomicBoolean pendingServerDiagnose = new AtomicBoolean(false);
    private static final Map<Integer, int[]> cachedMultiplayerTrades = new ConcurrentHashMap<>();

    public static void cacheMerchantOffers(int entityId, MerchantOffers offers) {
        if (entityId < 0 || offers == null || offers.isEmpty()) {
            return;
        }
        int total = offers.size();
        int locked = 0;
        for (MerchantOffer offer : offers) {
            if (offer.isOutOfStock()) {
                locked++;
            }
        }
        cachedMultiplayerTrades.put(entityId, new int[]{total, locked});
        if (lastDiagnosedEntityId == entityId) {
            lastDiagnoseTime = 0;
        }
    }

    public static void setTargetedVillager(Minecraft client, Villager clientVillager) {
        if (clientVillager == null || !clientVillager.isAlive()) {
            return;
        }

        long now = System.currentTimeMillis();
        lastSeenTimestamp = now;

        int entityId = clientVillager.getId();
        if (entityId == lastDiagnosedEntityId && (now - lastDiagnoseTime) < DIAGNOSE_INTERVAL_MS) {
            return;
        }

        MinecraftServer singleplayerServer = (client != null) ? client.getSingleplayerServer() : null;
        ClientLevel clientLevel = (client != null) ? client.level : null;

        if (singleplayerServer != null && clientLevel != null) {
            if (!pendingServerDiagnose.compareAndSet(false, true)) {
                return;
            }
            ResourceKey<Level> dimension = clientLevel.dimension();
            singleplayerServer.execute(() -> {
                try {
                    ServerLevel serverLevel = singleplayerServer.getLevel(dimension);
                    if (serverLevel != null) {
                        Entity serverEntity = serverLevel.getEntity(entityId);
                        if (serverEntity instanceof Villager serverVillager && serverVillager.isAlive()) {
                            VillagerStatusData diagnosed = VillagerDiagnosisEngine.diagnose(
                                serverVillager,
                                clientLevel,
                                serverLevel,
                                null
                            );
                            currentStatus = diagnosed;
                            VillagerHighlightRenderer.updateFromStatus(diagnosed);
                            lastDiagnosedEntityId = entityId;
                            long doneTime = System.currentTimeMillis();
                            lastDiagnoseTime = doneTime;
                            lastSeenTimestamp = doneTime;
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    pendingServerDiagnose.set(false);
                }
            });
            return;
        }

        int[] cachedTrades = cachedMultiplayerTrades.get(entityId);
        currentStatus = VillagerDiagnosisEngine.diagnose(
            clientVillager,
            clientLevel,
            null,
            cachedTrades
        );
        VillagerHighlightRenderer.updateFromStatus(currentStatus);
        lastDiagnosedEntityId = entityId;
        lastDiagnoseTime = now;
    }

    public static VillagerStatusData getCurrentStatus() {
        VillagerStatusData status = currentStatus;
        if (status == null) {
            return null;
        }

        if (System.currentTimeMillis() - lastSeenTimestamp > FADE_TIMEOUT_MS) {
            currentStatus = null;
            return null;
        }

        return status;
    }

    public static void clear() {
        currentStatus = null;
        lastSeenTimestamp = 0;
        lastDiagnosedEntityId = -1;
        lastDiagnoseTime = 0;
        pendingServerDiagnose.set(false);
        cachedMultiplayerTrades.clear();
        VillagerHighlightRenderer.clear();
    }
}
