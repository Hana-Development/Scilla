package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Bat;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.aster.schedule.Schedulers;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.concurrent.ThreadLocalRandom;

public class BatsScenario extends Scenario {

    @Override
    public String getName() {
        return "Bats";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.BAT_SPAWN_EGG)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>Whenever you kill a bat there is a 95% chance",
                        "<gray>to drop 1 Golden Apple and a 5% chance to kill you.")
                .build();
    }

    @EventHandler
    public void handleEntityDeath(EntityDeathEvent event) {
        if (event.getEntity() instanceof Bat bat && bat.getKiller() != null) {
            Player player = bat.getKiller();
            if (ThreadLocalRandom.current().nextInt(100) < 95) {
                UHCUtils.dropItem(bat.getLocation(), new ItemStack(Material.GOLDEN_APPLE));
                player.sendRichMessage(Message.BATS_LUCKY);
            } else {
                Schedulers.getEntityScheduler(player).execute(() -> player.setHealth(0));
                player.sendRichMessage(Message.BATS_UNLUCKY);
            }
        }
    }
}
