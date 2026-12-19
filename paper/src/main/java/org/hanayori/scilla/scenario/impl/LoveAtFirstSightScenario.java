package org.hanayori.scilla.scenario.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.item.ItemBuilder;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.scenario.annotations.IncompatibleWith;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;

@IncompatibleWith(RedVsBlueScenario.class)
public class LoveAtFirstSightScenario extends Scenario {

    @Inject
    private TeamService teamService;

    @Override
    public String getName() {
        return "Love At First Sight";
    }

    @Override
    public ItemStack getIcon() {
        return ItemBuilder.of(Material.ROSE_BUSH)
                .name("<#74D2ED>" + getName())
                .lore("<gray>The first person you right-click to will be your teammate!")
                .build();
    }

    @EventHandler
    public void handlePlayerTeamUp(PlayerInteractEntityEvent event) {
        if (event.getRightClicked() instanceof Player target) {
            Player player = event.getPlayer();

            Team playerTeam = UHCUtils.getTeam(player);
            Team targetTeam = UHCUtils.getTeam(target);

            if (!UHCUtils.isAlive(player.getUniqueId())
                    || !UHCUtils.isAlive(target.getUniqueId())
                    || playerTeam.getMembers(false).size() == 2) return;

            if (targetTeam.getMembers(false).size() == 2) {
                player.sendRichMessage(Message.LOVE_AT_FIRST_SIGHT_ALREADY_HAVE_TEAM);
                return;
            }

            teamService.getTeams().remove(targetTeam.getId());
            playerTeam.addMember(target);
            player.sendRichMessage(Message.LOVE_AT_FIRST_SIGHT_TEAM_WITH.replace("<player>", target.getName()));
            target.sendRichMessage(Message.LOVE_AT_FIRST_SIGHT_TEAM_WITH.replace("<player>", player.getName()));
        }
    }
}
