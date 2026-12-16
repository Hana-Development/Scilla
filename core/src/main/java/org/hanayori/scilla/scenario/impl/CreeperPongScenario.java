package org.hanayori.scilla.scenario.impl;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaPlayerScatterEvent;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.ItemStackUtils;
import org.hanayori.scilla.utils.PlayerUtils;

public class CreeperPongScenario extends Scenario {

    @Override
    public String getName() {
        return "Creeper Pong";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.CREEPER_SPAWN_EGG)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Players start with a stack of Charged Creeper Spawn Eggs,",
                        "<gray>Knockback X stick and an Unbreaking X Flint and Steel.")
                .build();
    }

    @EventHandler
    public void handlePlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Player player = event.getPlayer();
            ItemStack item = PlayerUtils.getItemInHand(player);
            if (ItemStackUtils.isNull(item)) return;

            if (item.getType() == Material.CREEPER_SPAWN_EGG) {
                if (item.getAmount() == 1) {
                    PlayerUtils.setItemInHand(player, null);
                } else {
                    item.setAmount(item.getAmount() - 1);
                }

                event.setCancelled(true);
                Block block = event.getClickedBlock();
                if (block == null) return;

                Location location = block.getLocation();
                World world = location.getWorld();
                if (world == null) return;

                Creeper creeper = (Creeper)
                        world.spawnEntity(location.clone().add(0.0, 1.0, 0.0), EntityType.CREEPER);
                creeper.setPowered(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerScatter(ScillaPlayerScatterEvent event) {
        Player player = event.getPlayer();
        PlayerInventory inventory = player.getInventory();

        inventory.addItem(ItemBuilder.of(Material.CREEPER_SPAWN_EGG)
                .amount(64)
                .name("<aqua>Spawn Charged Creeper")
                .build());
        inventory.addItem(ItemBuilder.of(Material.STICK)
                .enchant(Enchantment.KNOCKBACK, 10)
                .build());
        inventory.addItem(ItemBuilder.of(Material.FLINT_AND_STEEL)
                .enchant(Enchantment.UNBREAKING, 10)
                .build());
    }
}
