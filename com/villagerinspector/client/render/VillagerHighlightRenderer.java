package com.villagerinspector.client.render;

import com.villagerinspector.client.VillagerClientCache;
import com.villagerinspector.config.ModConfig;
import com.villagerinspector.data.VillagerStatusData;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.gizmos.TextGizmo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

public class VillagerHighlightRenderer {
    private static volatile int pinnedVillagerId = -1;
    private static volatile BlockPos pinnedBedPos = null;
    private static volatile BlockPos pinnedWorkstationPos = null;

    public static int toggleHighlight(VillagerStatusData data) {
        if (data == null) {
            if (pinnedVillagerId != -1) {
                clear();
                return 0;
            }
            return -1;
        }

        if (pinnedVillagerId == data.getEntityId()) {
            clear();
            return 0;
        }

        BlockPos bed = data.getBedPos();
        BlockPos ws = data.getWorkstationPos();
        if (bed == null && ws == null) {
            return -2;
        }

        pinnedVillagerId = data.getEntityId();
        pinnedBedPos = bed;
        pinnedWorkstationPos = ws;
        return 1;
    }

    public static boolean isHighlighted(int entityId) {
        return pinnedVillagerId != -1 && pinnedVillagerId == entityId;
    }

    public static void updateFromStatus(VillagerStatusData data) {
        if (data != null && pinnedVillagerId == data.getEntityId()) {
            pinnedBedPos = data.getBedPos();
            pinnedWorkstationPos = data.getWorkstationPos();
        }
    }

    public static void clear() {
        pinnedVillagerId = -1;
        pinnedBedPos = null;
        pinnedWorkstationPos = null;
    }

    public static void emitHighlights() {
        Minecraft client = Minecraft.getInstance();
        if (client == null || client.player == null || client.level == null) {
            return;
        }

        ModConfig config = ModConfig.get();
        if (config.highlightMode == ModConfig.HighlightMode.OFF) {
            return;
        }

        BlockPos bedPos = null;
        BlockPos wsPos = null;

        if (pinnedVillagerId != -1) {
            bedPos = pinnedBedPos;
            wsPos = pinnedWorkstationPos;
        } else if (config.highlightMode == ModConfig.HighlightMode.AUTO_WHILE_LOOKING) {
            VillagerStatusData data = VillagerClientCache.getCurrentStatus();
            if (data != null) {
                bedPos = data.getBedPos();
                wsPos = data.getWorkstationPos();
            }
        }

        if (bedPos == null && wsPos == null) {
            return;
        }

        Vec3 playerPos = client.player.position();
        boolean alwaysOnTop = config.highlightThroughWalls;

        if (bedPos != null && config.showBed) {
            int stroke = config.bedHighlightColor.getStrokeColor();
            int fill = config.bedHighlightColor.getFillColor();
            GizmoProperties boxProps = Gizmos.cuboid(bedPos, 0.02f, GizmoStyle.strokeAndFill(stroke, 2.5f, fill));
            if (alwaysOnTop) {
                boxProps.setAlwaysOnTop();
            }
            int dist = (int) Math.sqrt(bedPos.distToCenterSqr(playerPos.x, playerPos.y, playerPos.z));
            String label = Component.translatable("hud.villagerinspector.bed").getString() + " (" + dist + "m)";
            GizmoProperties textProps = Gizmos.billboardText(
                label,
                Vec3.atLowerCornerWithOffset(bedPos, 0.5, 1.15, 0.5),
                TextGizmo.Style.forColorAndCentered(stroke).withScale(0.18f)
            );
            if (alwaysOnTop) {
                textProps.setAlwaysOnTop();
            }
        }

        if (wsPos != null && config.showWorkstation) {
            int stroke = config.workstationHighlightColor.getStrokeColor();
            int fill = config.workstationHighlightColor.getFillColor();
            GizmoProperties boxProps = Gizmos.cuboid(wsPos, 0.02f, GizmoStyle.strokeAndFill(stroke, 2.5f, fill));
            if (alwaysOnTop) {
                boxProps.setAlwaysOnTop();
            }
            int dist = (int) Math.sqrt(wsPos.distToCenterSqr(playerPos.x, playerPos.y, playerPos.z));
            String label = Component.translatable("hud.villagerinspector.workstation").getString() + " (" + dist + "m)";
            GizmoProperties textProps = Gizmos.billboardText(
                label,
                Vec3.atLowerCornerWithOffset(wsPos, 0.5, 1.35, 0.5),
                TextGizmo.Style.forColorAndCentered(stroke).withScale(0.18f)
            );
            if (alwaysOnTop) {
                textProps.setAlwaysOnTop();
            }
        }
    }
}
