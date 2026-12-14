package com.villagerinspector.diagnosis;

import com.villagerinspector.data.OverallStatus;
import com.villagerinspector.data.VillagerIssue;
import com.villagerinspector.data.VillagerStatusData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

public class VillagerDiagnosisEngine {

    public static VillagerStatusData diagnose(Villager villager, Level clientLevel, ServerLevel serverLevel, int[] cachedTrades) {
        if (villager == null) return null;

        int entityId = villager.getId();
        BlockPos villagerPos = villager.blockPosition();
        VillagerData data = villager.getVillagerData();
        int level = data.level();
        int xp = villager.getVillagerXp();
        int maxXp = VillagerData.getMaxXpPerLevel(level);

        String professionId = "none";
        try {
            professionId = data.profession().unwrapKey().map(k -> k.identifier().getPath()).orElse("none");
        } catch (Throwable ignored) {}

        String profName;
        try {
            profName = data.profession().value().name().getString();
        } catch (Throwable t) {
            profName = Component.translatable("hud.villagerinspector.villager").getString();
        }

        boolean isUnemployed = data.profession().is(VillagerProfession.NONE);
        boolean isNitwit = data.profession().is(VillagerProfession.NITWIT);
        boolean isNoneOrNitwit = isUnemployed || isNitwit;
        boolean isBaby = villager.isBaby();
        int ageTicks = villager.getAge();

        boolean hasServerData = (serverLevel != null);
        Level activeWorld = hasServerData ? serverLevel : (clientLevel != null ? clientLevel : villager.level());

        BlockPos bedPos = null;
        if (hasServerData) {
            try {
                bedPos = villager.getBrain().getMemory(MemoryModuleType.HOME).map(GlobalPos::pos).orElse(null);
            } catch (Throwable ignored) {}
        } else if (clientLevel != null) {
            BlockPos closest = null;
            double closestDistSq = Double.MAX_VALUE;
            for (BlockPos p : BlockPos.betweenClosed(villagerPos.offset(-12, -4, -12), villagerPos.offset(12, 4, 12))) {
                try {
                    BlockState state = clientLevel.getBlockState(p);
                    if (PoiTypes.hasPoi(state)) {
                        Optional<Holder<PoiType>> poiOpt = PoiTypes.forState(state);
                        if (poiOpt.isPresent() && poiOpt.get().is(PoiTypes.HOME)) {
                            double dSq = p.distSqr(villagerPos);
                            if (dSq < closestDistSq) {
                                closestDistSq = dSq;
                                closest = p.immutable();
                            }
                        }
                    }
                } catch (Throwable ignored) {}
            }
            if (closest != null) {
                bedPos = closest;
            }
        }
        boolean hasBed = (bedPos != null);

        BlockPos workstationPos = null;
        Predicate<Holder<PoiType>> jobSitePred = null;
        try {
            jobSitePred = data.profession().value().heldJobSite();
        } catch (Throwable ignored) {}

        if (!isNoneOrNitwit && !isBaby) {
            if (hasServerData) {
                try {
                    workstationPos = villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).map(GlobalPos::pos).orElse(null);
                    if (workstationPos == null) {
                        workstationPos = villager.getBrain().getMemory(MemoryModuleType.POTENTIAL_JOB_SITE).map(GlobalPos::pos).orElse(null);
                    }
                } catch (Throwable ignored) {}
            } else if (clientLevel != null && jobSitePred != null) {
                BlockPos closest = null;
                double closestDistSq = Double.MAX_VALUE;
                for (BlockPos p : BlockPos.betweenClosed(villagerPos.offset(-12, -4, -12), villagerPos.offset(12, 4, 12))) {
                    try {
                        BlockState state = clientLevel.getBlockState(p);
                        if (PoiTypes.hasPoi(state)) {
                            Optional<Holder<PoiType>> poiOpt = PoiTypes.forState(state);
                            if (poiOpt.isPresent() && jobSitePred.test(poiOpt.get())) {
                                double dSq = p.distSqr(villagerPos);
                                if (dSq < closestDistSq) {
                                    closestDistSq = dSq;
                                    closest = p.immutable();
                                }
                            }
                        }
                    } catch (Throwable ignored) {}
                }
                if (closest != null) {
                    workstationPos = closest;
                }
            }
        }

        boolean hasWorkstation;
        if (isNoneOrNitwit || isBaby) {
            hasWorkstation = true;
        } else if (hasServerData) {
            hasWorkstation = (workstationPos != null);
        } else {
            hasWorkstation = (workstationPos != null) || (level > 1 || xp > 0);
        }

        float health = villager.getHealth();
        float maxHealth = villager.getMaxHealth();
        boolean isPanicked = false;
        try {
            if (hasServerData) {
                isPanicked = villager.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE) ||
                             villager.getLastHurtByMob() != null;
            }
            if (!isPanicked && activeWorld != null) {
                List<Monster> hostiles = activeWorld.getEntitiesOfClass(
                    Monster.class,
                    villager.getBoundingBox().inflate(10.0),
                    m -> m.isAlive() && m.getTarget() == villager
                );
                if (!hostiles.isEmpty()) {
                    isPanicked = true;
                }
            }
        } catch (Throwable ignored) {}

        int foodPoints = 0;
        if (hasServerData) {
            try {
                SimpleContainer inv = villager.getInventory();
                if (inv != null) {
                    for (int i = 0; i < inv.getContainerSize(); i++) {
                        ItemStack stack = inv.getItem(i);
                        if (stack.is(Items.BREAD)) {
                            foodPoints += stack.getCount() * 4;
                        } else if (stack.is(Items.CARROT) || stack.is(Items.POTATO) || stack.is(Items.BEETROOT)) {
                            foodPoints += stack.getCount();
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }

        boolean canBreed = hasServerData && (foodPoints >= 12) && !isBaby && (ageTicks == 0);

        int lockedTradesCount = 0;
        int totalTradesCount = 0;
        boolean tradesKnown = false;

        if (isNoneOrNitwit || isBaby) {
            tradesKnown = true;
        } else if (hasServerData) {
            try {
                MerchantOffers offers = villager.getOffers();
                if (offers != null) {
                    totalTradesCount = offers.size();
                    for (MerchantOffer offer : offers) {
                        if (offer.isOutOfStock()) {
                            lockedTradesCount++;
                        }
                    }
                    tradesKnown = true;
                }
            } catch (Throwable ignored) {}
        } else if (cachedTrades != null && cachedTrades.length >= 2) {
            totalTradesCount = cachedTrades[0];
            lockedTradesCount = cachedTrades[1];
            tradesKnown = true;
        }

        List<VillagerIssue> issues = new ArrayList<>();

        if (health / Math.max(maxHealth, 1.0f) <= 0.40f) {
            issues.add(new VillagerIssue(
                VillagerIssue.Severity.DANGER,
                Component.translatable("issue.villagerinspector.low_health", String.format("%.0f", health), String.format("%.0f", maxHealth)).getString()
            ));
        }

        if (isPanicked) {
            issues.add(new VillagerIssue(
                VillagerIssue.Severity.DANGER,
                Component.translatable("issue.villagerinspector.panicked").getString()
            ));
        }

        if (!isNoneOrNitwit && !isBaby && !hasWorkstation) {
            issues.add(new VillagerIssue(
                VillagerIssue.Severity.WARNING,
                Component.translatable("issue.villagerinspector.no_workstation").getString()
            ));
        }

        if (!hasBed) {
            issues.add(new VillagerIssue(
                VillagerIssue.Severity.WARNING,
                Component.translatable("issue.villagerinspector.no_bed").getString()
            ));
        }

        if (tradesKnown && totalTradesCount > 0) {
            if (lockedTradesCount == totalTradesCount) {
                issues.add(new VillagerIssue(
                    VillagerIssue.Severity.WARNING,
                    Component.translatable("issue.villagerinspector.all_trades_locked").getString()
                ));
            } else if (lockedTradesCount > 0) {
                issues.add(new VillagerIssue(
                    VillagerIssue.Severity.WARNING,
                    Component.translatable("issue.villagerinspector.some_trades_locked", lockedTradesCount, totalTradesCount).getString()
                ));
            }
        }

        if (hasServerData && !isBaby && !canBreed) {
            if (foodPoints < 12) {
                issues.add(new VillagerIssue(
                    VillagerIssue.Severity.WARNING,
                    Component.translatable("issue.villagerinspector.insufficient_food", foodPoints).getString()
                ));
            } else if (ageTicks > 0) {
                issues.add(new VillagerIssue(
                    VillagerIssue.Severity.WARNING,
                    Component.translatable("issue.villagerinspector.breeding_cooldown", ageTicks / 20).getString()
                ));
            }
        }

        OverallStatus status = OverallStatus.OPTIMAL;
        for (VillagerIssue issue : issues) {
            if (issue.getSeverity() == VillagerIssue.Severity.DANGER) {
                status = OverallStatus.DANGER;
                break;
            } else if (issue.getSeverity() == VillagerIssue.Severity.WARNING) {
                status = OverallStatus.WARNING;
            }
        }

        return new VillagerStatusData(
            entityId,
            villagerPos,
            professionId,
            profName,
            isNoneOrNitwit,
            isNitwit,
            level,
            xp,
            maxXp,
            hasBed,
            bedPos,
            hasWorkstation,
            workstationPos,
            health,
            maxHealth,
            isPanicked,
            isBaby,
            ageTicks,
            foodPoints,
            canBreed,
            lockedTradesCount,
            totalTradesCount,
            hasServerData,
            tradesKnown,
            issues,
            status
        );
    }
}
