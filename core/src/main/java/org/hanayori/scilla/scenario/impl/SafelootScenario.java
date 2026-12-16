package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.metadata.MetaKey;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.scenario.annotations.Required;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.UHCUtils;

@Required(TimebombScenario.class)
public class SafelootScenario extends Scenario {

    public static MetaKey<Team> CHEST_KEY = MetaKey.create("scilla:safeloot-chest-key", Team.class);

    @Override
    public String getName() {
        return "Safeloot";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.LEVER)
                .name("<#74D2ED>" + getName())
                .lore("<gray>The Timebomb chest will be locked to the killer.")
                .build();
    }

    @EventHandler
    public void handlePlayerInteractEvent(PlayerInteractEvent event) {
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            Block block = event.getClickedBlock();
            if (block == null || block.getType() != Material.CHEST) return;

            Player player = event.getPlayer();
            Metadata.provideForBlock(block).get(CHEST_KEY).ifPresent(team -> {
                if (UHCUtils.getTeam(player) != team) {
                    event.setCancelled(true);
                    player.sendRichMessage(Message.SAFELOOT_LOCKED);
                }
            });
        }
    }
}
