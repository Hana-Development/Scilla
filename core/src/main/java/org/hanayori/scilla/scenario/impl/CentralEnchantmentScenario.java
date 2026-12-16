package org.hanayori.scilla.scenario.impl;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.api.event.ScillaMinuteEvent;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.metadata.MetaKey;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;

public class CentralEnchantmentScenario extends Scenario {

    @Inject
    private GameService gameService;

    private final MetaKey<Boolean> ENCHANT_KEY = MetaKey.create("scilla:enchant-key", Boolean.class);

    @Override
    public String getName() {
        return "Central Enchantment";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.ENCHANTING_TABLE)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Players cannot craft enchanting tables, but",
                        "<gray>a single, pre-placed enchanting table exists at",
                        "<gray> the world center (0,0). This creates a high-risk,",
                        "<gray>high-reward area that teams must fight to control.")
                .build();
    }

    @EventHandler
    public void handleMinutes(ScillaMinuteEvent event) {
        int minute = event.getMinutes();
        if (minute != 1) return;

        World world = Bukkit.getWorld(gameService.getRegistry().getUhcWorld());
        if (world == null) return;

        Location center = new Location(world, 0, 0, 0);
        int highestY = world.getHighestBlockYAt(center);

        Location tableLocation = new Location(world, 0, highestY + 2, 0);
        Block block = tableLocation.getBlock();
        block.setType(Material.ENCHANTING_TABLE);

        Metadata.provideForBlock(block).put(ENCHANT_KEY, true);
    }

    @EventHandler
    public void handleCrafting(PrepareItemCraftEvent event) {
        Recipe recipe = event.getRecipe();
        if (recipe == null) return;

        if (recipe.getResult().getType() == Material.ENCHANTING_TABLE) {
            event.getInventory().setResult(new ItemStack(Material.AIR));
        }
    }

    @EventHandler
    public void handleBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        if (block.getType() != Material.ENCHANTING_TABLE) return;

        boolean enchant = Metadata.provideForBlock(block).getOrDefault(ENCHANT_KEY, false);
        if (enchant) {
            event.setCancelled(true);
            player.sendRichMessage(Message.SCENARIO_BLOCK_ACTION.replace("<scenario>", this.getName()));
        }
    }

    @EventHandler
    public void handleInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        Block block = event.getClickedBlock();
        if (block == null) return;
        if (block.getType() != Material.ENCHANTING_TABLE) return;

        boolean enchant = Metadata.provideForBlock(block).getOrDefault(ENCHANT_KEY, false);
        if (!enchant) {
            event.setCancelled(true);
            player.sendRichMessage(Message.SCENARIO_BLOCK_ACTION.replace("<scenario>", this.getName()));
        }
    }
}
