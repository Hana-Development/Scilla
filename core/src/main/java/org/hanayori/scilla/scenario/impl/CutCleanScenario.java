package org.hanayori.scilla.scenario.impl;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;
import org.hanayori.scilla.utils.scenario.OreType;

@IncompatibleWith(RandomizerScenario.class)
public class CutCleanScenario extends Scenario {

    @Override
    public String getName() {
        return "Cut Clean";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.IRON_INGOT)
                .name("<#74D2ED>" + getName())
                .lore("<gray>All ores and animal food will be", "<gray>dropped in it's smelted version.")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockBreakEvent(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        if (player.getGameMode() == GameMode.CREATIVE) return;

        Location location = block.getLocation();
        if (block.getType() == Material.GRAVEL) {
            block.setType(Material.AIR);
            UHCUtils.dropItem(location, new ItemStack(Material.FLINT));
            return;
        }

        Material material = block.getType();
        OreType.get(material).ifPresent(oreType -> {
            Material result = oreType.getSmelted();
            int multiply = getOreMultiplier();

            if (result != oreType.getOutput()) {
                event.setExpToDrop(0);
                block.setType(Material.AIR);

                UHCUtils.spawnXpOrb(location, oreType.getExp());
                UHCUtils.dropItem(location, ItemStackUtils.of(result, oreType.getBaseAmount() * multiply));
            } else {
                ItemStack tool = PlayerUtils.getItemInHand(player);
                if (tool.containsEnchantment(Enchantment.FORTUNE)) {
                    int dropAmount = Utilities.getFortuneDrop(material, tool.getEnchantmentLevel(Enchantment.FORTUNE));
                    UHCUtils.dropItem(location, ItemStackUtils.of(result, dropAmount * multiply));
                }
            }
        });
    }

    private int getOreMultiplier() {
        ScenarioService scenarioService = Scilla.getService(ScenarioService.class);
        if (scenarioService.isEnabled("Double Ores")) {
            return 2;
        } else if (scenarioService.isEnabled("Triple Ores")) {
            return 3;
        }
        return 1;
    }

    @EventHandler
    public void handleEntityDeathEvent(EntityDeathEvent event) {
        switch (event.getEntityType()) {
            case COW, MOOSHROOM -> {
                event.getDrops().clear();
                event.getDrops().add(ItemStackUtils.of(Material.LEATHER));
                event.getDrops().add(ItemStackUtils.of(Material.COOKED_BEEF, 3));
            }
            case PIG -> {
                event.getDrops().clear();
                event.getDrops().add(ItemStackUtils.of(Material.COOKED_PORKCHOP, 3));
            }
            case CHICKEN -> {
                event.getDrops().clear();
                event.getDrops().add(ItemStackUtils.of(Material.COOKED_CHICKEN, 1));
                if (!Scilla.getService(ScenarioService.class).isEnabled("Bald Chicken")) {
                    event.getDrops().add(ItemStackUtils.of(Material.FEATHER, 1));
                }
            }
            case HORSE -> {
                event.getDrops().clear();
                event.getDrops().add(ItemStackUtils.of(Material.LEATHER, 1));
            }
            case SHEEP -> {
                event.getDrops().clear();
                Sheep sheep = (Sheep) event.getEntity();
                if (!sheep.isSheared()) {
                    event.getDrops().add(ItemStackUtils.of(Material.WHITE_WOOL, 1));
                }
                event.getDrops().add(ItemStackUtils.of(Material.COOKED_MUTTON, 3));
            }
            default -> {}
        }
    }
}
