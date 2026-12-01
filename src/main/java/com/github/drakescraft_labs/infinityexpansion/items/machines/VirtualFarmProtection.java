package com.github.drakescraft_labs.infinityexpansion.items.machines;

import java.util.Set;

import javax.annotation.Nullable;

import me.mrCookieSlime.Slimefun.api.BlockStorage;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockFadeEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Prevents placed Virtual Farm machines (grass block and nylium variants) from
 * decaying into dirt or netherrack when covered by other blocks or grazed, and
 * from being tilled into farmland or flattened into a dirt path.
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

    static boolean isConvertingTool(@Nullable Material tool) {
        return tool != null && (tool.name().endsWith("_HOE") || tool.name().endsWith("_SHOVEL"));
    }

    static boolean shouldDenyToolUse(
            @Nullable Material blockType,
            @Nullable Material tool,
            @Nullable String slimefunId
    ) {
        return isProtectedFarmMaterial(blockType) && isConvertingTool(tool) && isVirtualFarmId(slimefunId);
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

    // Not ignoreCancelled: a denied block use (sneak-click) still lets the held tool act.
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onToolUse(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        ItemStack item = event.getItem();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || block == null || item == null
                || !isProtectedFarmMaterial(block.getType()) || !isConvertingTool(item.getType())) {
            return;
        }
        String id = BlockStorage.getLocationInfo(block.getLocation(), "id");
        if (shouldDenyToolUse(block.getType(), item.getType(), id)) {
            event.setUseItemInHand(Event.Result.DENY);
        }
    }
}
