package com.github.drakescraft_labs.infinityexpansion.items.machines;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VirtualFarmProtectionTest {

    @Test
    void cancelsFadeForAllVirtualFarmVariants() {
        assertTrue(VirtualFarmProtection.shouldCancelFade(Material.GRASS_BLOCK, "BASIC_VIRTUAL_FARM"));
        assertTrue(VirtualFarmProtection.shouldCancelFade(Material.CRIMSON_NYLIUM, "ADVANCED_VIRTUAL_FARM"));
        assertTrue(VirtualFarmProtection.shouldCancelFade(Material.WARPED_NYLIUM, "INFINITY_VIRTUAL_FARM"));
    }

    @Test
    void allowsFadeForVanillaBlocksAndOtherMachines() {
        assertFalse(VirtualFarmProtection.shouldCancelFade(Material.GRASS_BLOCK, null));
        assertFalse(VirtualFarmProtection.shouldCancelFade(Material.GRASS_BLOCK, "BASIC_TREE_GROWER"));
        assertFalse(VirtualFarmProtection.shouldCancelFade(Material.DIRT, "BASIC_VIRTUAL_FARM"));
        assertFalse(VirtualFarmProtection.shouldCancelFade(null, "BASIC_VIRTUAL_FARM"));
    }

    @Test
    void cancelsGrazingToDirtOrNetherrackOnlyForVirtualFarms() {
        assertTrue(VirtualFarmProtection.shouldCancelEntityChange(
                Material.GRASS_BLOCK, Material.DIRT, "BASIC_VIRTUAL_FARM"));
        assertTrue(VirtualFarmProtection.shouldCancelEntityChange(
                Material.CRIMSON_NYLIUM, Material.NETHERRACK, "ADVANCED_VIRTUAL_FARM"));
        assertTrue(VirtualFarmProtection.shouldCancelEntityChange(
                Material.WARPED_NYLIUM, Material.NETHERRACK, "INFINITY_VIRTUAL_FARM"));

        assertFalse(VirtualFarmProtection.shouldCancelEntityChange(
                Material.GRASS_BLOCK, Material.DIRT, null));
        assertFalse(VirtualFarmProtection.shouldCancelEntityChange(
                Material.GRASS_BLOCK, Material.AIR, "BASIC_VIRTUAL_FARM"));
    }

    @Test
    void deniesHoeAndShovelOnlyOnVirtualFarms() {
        assertTrue(VirtualFarmProtection.shouldDenyToolUse(
                Material.GRASS_BLOCK, Material.DIAMOND_HOE, "BASIC_VIRTUAL_FARM"));
        assertTrue(VirtualFarmProtection.shouldDenyToolUse(
                Material.GRASS_BLOCK, Material.NETHERITE_SHOVEL, "BASIC_VIRTUAL_FARM"));

        assertFalse(VirtualFarmProtection.shouldDenyToolUse(
                Material.GRASS_BLOCK, Material.DIAMOND_HOE, null));
        assertFalse(VirtualFarmProtection.shouldDenyToolUse(
                Material.GRASS_BLOCK, Material.BONE_MEAL, "BASIC_VIRTUAL_FARM"));
        assertFalse(VirtualFarmProtection.shouldDenyToolUse(
                Material.GRASS_BLOCK, null, "BASIC_VIRTUAL_FARM"));
    }
}
