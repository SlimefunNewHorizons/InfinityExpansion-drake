package com.github.drakescraft_labs.infinityexpansion.items.machines;

import java.util.Set;

import javax.annotation.Nullable;

import me.mrCookieSlime.Slimefun.api.BlockStorage;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;

/**
 * Prevents placed Virtual Farm machines (grass block and nylium variants) from
 * decaying into dirt or netherrack when covered by other blocks or grazed.
 */
public final class VirtualFarmProtection implements Listener {

    private static final Set<String> VIRTUAL_FARM_IDS = Set.of(
            "BASIC_VIRTUAL_FARM",
            "ADVANCED_VIRTUAL_FARM",
            "INFINITY_VIRTUAL_FARM"
    );

    static boolean isProtectedFarmMaterial(@Nullable Material material) {
        return material == Material.GRASS_BLOCK
                || material == Material.CRIMSON_NYLIUM
                || material == Material.WARPED_NYLIUM;
    }

    static boolean isVirtualFarmId(@Nullable String id) {
        return id != null && VIRTUAL_FARM_IDS.contains(id);
    }

    static boolean shouldCancelFade(@Nullable Material blockType, @Nullable String slimefunId) {
        return isProtectedFarmMaterial(blockType) && isVirtualFarmId(slimefunId);
    }

    static boolean shouldCancelEntityChange(
            @Nullable Material blockType,
            @Nullable Material targetType,
            @Nullable String slimefunId
    ) {
        return isProtectedFarmMaterial(blockType)
                && (targetType == Material.DIRT || targetType == Material.NETHERRACK)
                && isVirtualFarmId(slimefunId);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockFade(BlockFadeEvent event) {
        Block block = event.getBlock();
        if (!isProtectedFarmMaterial(block.getType())) {
            return;
        }
        String id = BlockStorage.getLocationInfo(block.getLocation(), "id");
        if (shouldCancelFade(block.getType(), id)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {
        Block block = event.getBlock();
        if (!isProtectedFarmMaterial(block.getType())) {
            return;
        }
        String id = BlockStorage.getLocationInfo(block.getLocation(), "id");
        if (shouldCancelEntityChange(block.getType(), event.getTo(), id)) {
            event.setCancelled(true);
        }
    }
}
