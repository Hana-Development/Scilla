package org.hanayori.scilla.scenario.impl;

import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.MaterialUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.scenario.RandomizerUtils;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Collection;

@IncompatibleWith({FlowerPowerScenario.class, CutCleanScenario.class})
public class RandomizerScenario extends Scenario {

    private RandomizerUtils utils;

    @Override
    public String getName() {
        return "Randomizer";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.GRASS_BLOCK)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Every block you break or entity you kill", "<gray>have a randomly partner drop.")
                .build();
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getBlock();
        Block blockBelow = block.getRelative(BlockFace.DOWN);
        Block blockToBreak = MaterialUtils.isDoublePlant(blockBelow) ? blockBelow : block;
        Location location = blockToBreak.getLocation();
        Object object = utils.getDropItem(blockToBreak);

        blockToBreak.setType(Material.AIR);

        if (object instanceof Material mat) {
            UHCUtils.dropItem(location, ItemStackUtils.of(mat));
        } else {
            Collection<ItemStack> drops =
                    RandomizerUtils.get().getLootTableHelper().getLootItems(location, event.getPlayer(), (int) object);
            for (ItemStack drop : drops) {
                UHCUtils.dropItem(location, drop);
            }
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        EntityType entityType = event.getEntityType();
        ItemStack drop = utils.getDropItem(entityType);
        event.getDrops().clear();
        event.getDrops().add(drop);
    }

    @Override
    public void onEnable() {
        utils = RandomizerUtils.get();
    }
}
