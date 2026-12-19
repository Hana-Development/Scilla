package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;

public class DoNotDisturbScenario extends Scenario {

    @Inject
    private GameService gameService;

    @Override
    public String getName() {
        return "Do Not Disturb";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.RED_BED)
                .name("<#74D2ED>" + getName())
                .lore(
                        "<gray>If you hit a player, it will lock you with that",
                        "<gray>player or team for 30 seconds. Every time you hit",
                        "<gray>that player or team, the timer will refresh until",
                        "<gray>the 30 seconds are up and can be attacked by another player or team.")
                .build();
    }

    @EventHandler
    public void handlePlayerDamageByPlayer(EntityDamageByEntityEvent event) {
        if (event.isCancelled()) return;
        if (!(event.getEntity() instanceof Player damaged)) return;

        Player damager = resolvePlayerDamager(event.getDamager());
        if (damager == null) return;

        Team damagerTeam = UHCUtils.getTeam(damager);
        Team damagedTeam = UHCUtils.getTeam(damaged);

        if (!UHCUtils.isInCombat(damagerTeam) && !UHCUtils.isInCombat(damagedTeam)) {
            sendLinkedMessage(damagerTeam, damagedTeam, damager.getName(), damaged.getName());
            return;
        }

        if (!UHCUtils.isCombatWith(damagerTeam, damagedTeam) || !UHCUtils.isCombatWith(damagedTeam, damagerTeam)) {
            event.setCancelled(true);
            damagerTeam.sendMessage(Message.DO_NOT_DISTURB_NOT_LINKED_TO);
        }
    }

    private Player resolvePlayerDamager(Entity entity) {
        if (entity instanceof Player player) {
            return player;
        }
        if (entity instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    private void sendLinkedMessage(Team damagerTeam, Team damagedTeam, String damagerName, String damagedName) {
        boolean isTeam = gameService.getGame().getSetting().getTeamSize() > 1;
        String damagerMessage = isTeam ? "Team #" + damagedTeam.getId() : damagedName;
        String damagedMessage = isTeam ? "Team #" + damagerTeam.getId() : damagerName;
        damagerTeam.sendMessage(Message.DO_NOT_DISTURB_LINKED_WITH.replace("<linked>", damagerMessage));
        damagedTeam.sendMessage(Message.DO_NOT_DISTURB_LINKED_WITH.replace("<linked>", damagedMessage));
    }
}
