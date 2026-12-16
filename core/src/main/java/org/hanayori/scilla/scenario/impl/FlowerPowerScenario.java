package org.hanayori.scilla.scenario.impl;

import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.MaterialUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.scenario.FlowerPowerUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;

@IncompatibleWith(RandomizerScenario.class)
public class FlowerPowerScenario extends Scenario {

    private FlowerPowerUtils utils;

    @Override
    public String getName() {
        return "Flower Power";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.POPPY)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Item will drop randomly when break the flower.")
                .build();
    }

    @EventHandler
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getBlock();
        Block blockBelow = block.getRelative(BlockFace.DOWN);
        Block blockToBreak = MaterialUtils.isFlower(blockBelow) ? blockBelow : block;
        if (MaterialUtils.isFlower(block) && MaterialUtils.isFlower(blockToBreak)) {
            Location location = blockToBreak.getLocation();
            blockToBreak.setType(Material.AIR);

            int dropXp = utils.getDropXp();
            if (dropXp > 0) {
                UHCUtils.spawnXpOrb(location, dropXp);
            }

            ItemStack drop = utils.getRandomDrop();
            UHCUtils.dropItem(location, drop);
        }
    }

    @Override
    public void onEnable() {
        utils = FlowerPowerUtils.get();
    }
}
