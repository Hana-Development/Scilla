package org.hanayori.scilla.scenario.impl;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;
import org.hanayori.scilla.utils.scenario.OreType;

import java.util.Optional;

@IncompatibleWith(TripleOreScenario.class)
public class DoubleOreScenario extends Scenario {

    @Inject
    private ScenarioService scenarioService;

    @Override
    public String getName() {
        return "Double Ores";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.REDSTONE_ORE)
                .name("<#74D2ED>" + getName())
                .lore("<gray>Ores are drop doubled.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Player player = event.getPlayer();

        if (player.getGameMode() == GameMode.CREATIVE
                || scenarioService.isEnabled("Cut Clean")) {
            return;
        }

        Block block = event.getBlock();
        Location clone = block.getLocation();
        Material material = block.getType();
        Optional<OreType> oreTypeOptional = OreType.get(material);
        if (oreTypeOptional.isPresent()) {
            OreType oreType = oreTypeOptional.get();
            Material result = oreType.getOutput();

            if (result == oreType.getSmelted()) {
                ItemStack tool = PlayerUtils.getItemInHand(player);
                if (tool.containsEnchantment(Enchantment.FORTUNE)) {
                    int dropAmount = Utilities.getFortuneDrop(material, tool.getEnchantmentLevel(Enchantment.FORTUNE));
                    UHCUtils.dropItem(clone, ItemStackUtils.of(result, dropAmount * 2));
                }
            } else {
                block.setType(Material.AIR);
                UHCUtils.spawnXpOrb(clone, oreType.getExp());
                UHCUtils.dropItem(clone, ItemStackUtils.of(result, oreType.getBaseAmount() * 2));
            }
        }
    }
}
