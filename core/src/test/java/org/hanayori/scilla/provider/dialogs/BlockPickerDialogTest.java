package org.hanayori.scilla.provider.dialogs;

import org.bukkit.Material;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BlockPickerDialogTest {

    @Test
    @SuppressWarnings("removal")
    void identifiesOnlyNonLegacyFullGlassBlocks() {
        assertTrue(BlockPickerDialog.isGlassBlock(Material.GLASS));
        assertTrue(BlockPickerDialog.isGlassBlock(Material.TINTED_GLASS));
        assertTrue(BlockPickerDialog.isGlassBlock(Material.RED_STAINED_GLASS));
        assertTrue(BlockPickerDialog.isGlassBlock(Material.LIGHT_BLUE_STAINED_GLASS));
        assertTrue(BlockPickerDialog.isGlassBlock(Material.WHITE_STAINED_GLASS));

        assertFalse(BlockPickerDialog.isGlassBlock(Material.GLASS_PANE));
        assertFalse(BlockPickerDialog.isGlassBlock(Material.RED_STAINED_GLASS_PANE));
        assertFalse(BlockPickerDialog.isGlassBlock(Material.GLASS_BOTTLE));
        assertFalse(BlockPickerDialog.isGlassBlock(Material.SPYGLASS));
        assertFalse(BlockPickerDialog.isGlassBlock(Material.BEDROCK));
        assertFalse(BlockPickerDialog.isGlassBlock(Material.LEGACY_GLASS));
        assertFalse(BlockPickerDialog.isGlassBlock(Material.LEGACY_STAINED_GLASS));
    }

    @Test
    void filtersMaterialsByCaseInsensitiveSearchTokens() {
        List<Material> materials = List.of(
                Material.BEDROCK,
                Material.RED_CONCRETE,
                Material.RED_STAINED_GLASS,
                Material.BLUE_STAINED_GLASS,
                Material.STONE_BRICKS,
                Material.MOSSY_STONE_BRICKS);

        assertEquals(materials, BlockPickerDialog.filterMaterials(materials, null));
        assertEquals(materials, BlockPickerDialog.filterMaterials(materials, ""));
        assertEquals(materials, BlockPickerDialog.filterMaterials(materials, "   "));

        assertEquals(
                List.of(Material.RED_STAINED_GLASS),
                BlockPickerDialog.filterMaterials(materials, "red glass"));
        assertEquals(
                List.of(Material.RED_STAINED_GLASS),
                BlockPickerDialog.filterMaterials(materials, "  GLASS RED "));
        assertEquals(
                List.of(Material.STONE_BRICKS, Material.MOSSY_STONE_BRICKS),
                BlockPickerDialog.filterMaterials(materials, "stone_bricks"));
        assertEquals(
                List.of(),
                BlockPickerDialog.filterMaterials(materials, "obsidian"));
    }

    @Test
    void formatsBlockLabelWithSpriteAndBlockName() {
        assertEquals(
                "<white><sprite:block/bedrock> Bedrock",
                BlockPickerDialog.formatBlockLabel(Material.BEDROCK, false));
        assertEquals(
                "<white><sprite:block/red_stained_glass> <green>Red Stained Glass",
                BlockPickerDialog.formatBlockLabel(Material.RED_STAINED_GLASS, true));
    }

    @Test
    void resolvesMappedAndNearestFallbackSprites() {
        assertEquals("<sprite:items:item/barrier>", BlockPickerDialog.spriteTag(Material.BARRIER));
        assertEquals("<sprite:block/grass_block_side>", BlockPickerDialog.spriteTag(Material.GRASS_BLOCK));
        assertEquals("<sprite:block/beacon>", BlockPickerDialog.spriteTag(Material.BEACON));
        assertEquals("<sprite:block/oak_log>", BlockPickerDialog.spriteTag(Material.OAK_WOOD));
        assertEquals("<sprite:block/oxidized_copper>", BlockPickerDialog.spriteTag(Material.WAXED_OXIDIZED_COPPER));
        assertEquals("<sprite:block/warped_stem>", BlockPickerDialog.spriteTag(Material.WARPED_HYPHAE));
    }

    @Test
    void identifiesInteractableFullBlocks() {
        assertTrue(BlockPickerDialog.isInteractableFullBlock(Material.CRAFTING_TABLE));
        assertTrue(BlockPickerDialog.isInteractableFullBlock(Material.FURNACE));
        assertTrue(BlockPickerDialog.isInteractableFullBlock(Material.BARREL));
        assertTrue(BlockPickerDialog.isInteractableFullBlock(Material.NOTE_BLOCK));
        assertTrue(BlockPickerDialog.isInteractableFullBlock(Material.COMMAND_BLOCK));

        assertFalse(BlockPickerDialog.isInteractableFullBlock(Material.BEDROCK));
        assertFalse(BlockPickerDialog.isInteractableFullBlock(Material.OBSIDIAN));
        assertFalse(BlockPickerDialog.isInteractableFullBlock(Material.STONE_BRICKS));
        assertFalse(BlockPickerDialog.isInteractableFullBlock(Material.BARRIER));
    }
}
