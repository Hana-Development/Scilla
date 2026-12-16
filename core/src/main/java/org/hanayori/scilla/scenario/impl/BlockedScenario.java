package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.metadata.MetaKey;
import org.hanayori.scilla.metadata.MetaStorage;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Metadata;

import java.util.UUID;

public class BlockedScenario extends Scenario {

    private final MetaKey<UUID> PLACED_BLOCK_KEY = MetaKey.create("scilla:blocked", UUID.class);

    @Override
    public String getName() {
        return "Blocked";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BRICKS)
                .name("<#74D2ED>" + getName())
                .lore("<gray>You cannot break block that you placed!")
                .build();
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        Metadata.provideForBlock(block).put(PLACED_BLOCK_KEY, player.getUniqueId());
    }

    @EventHandler(ignoreCancelled = true)
    public void handleBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();

        MetaStorage meta = Metadata.provideForBlock(block);
        UUID owner = meta.getOrNull(PLACED_BLOCK_KEY);
        if (owner == null) {
            return;
        }
        if (owner.equals(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendRichMessage("<red>Blocked is enabled, You cannot break blocks that you place.");
        } else {
            meta.remove(PLACED_BLOCK_KEY);
        }
    }
}
