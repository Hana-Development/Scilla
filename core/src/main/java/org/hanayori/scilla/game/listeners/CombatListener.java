package org.hanayori.scilla.game.listeners;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.StatType;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.cooldown.CombatCooldown;

public class CombatListener implements Listener {

    @Inject
    private ProfileService profileService;

    @Inject
    private ScenarioService scenarioService;

    @Inject
    private GameService gameService;

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void handlePlayerDamageByPlayer(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player damaged)) {
            return;
        }
        Player damager = resolvePlayerDamager(event.getDamager());
        if (damager == null) {
            return;
        }

        Team damagedTeam = UHCUtils.getTeam(damaged);
        Team damagerTeam = UHCUtils.getTeam(damager);

        if (damagedTeam != damagerTeam) {
            Profile profile = profileService.getProfile(damager.getUniqueId());
            profile.getStats(StatType.TOTAL_DAMAGE).increase((int) Math.round(event.getFinalDamage()));

            addCombatCooldown(damagedTeam, damagerTeam);
            addCombatCooldown(damagerTeam, damagedTeam);
        }
    }

    private static Player resolvePlayerDamager(Entity damager) {
        if (damager instanceof Player player) {
            return player;
        }
        if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Player shooter) {
            return shooter;
        }
        return null;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void handlePlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Team team = UHCUtils.getTeam(player);
        CombatCooldown cooldown = team.getStorage().getOrNull(KeyEx.COMBAT_COOLDOWN_KEY);
        if (cooldown == null) return;

        removeCombatCooldown(team);
    }

    private void addCombatCooldown(Team team, Team targetTeam) {
        CombatCooldown cooldown = team.getStorage().getOrNull(KeyEx.COMBAT_COOLDOWN_KEY);
        if (cooldown == null) {
            createCooldown(team, targetTeam);
            return;
        }

        if (cooldown.getTeam().isSame(targetTeam)) {
            cooldown.addCooldown(team, 30_000L);
        } else {
            cooldown.removeCooldown(team);
            createCooldown(team, targetTeam);
        }
    }

    private void createCooldown(Team team, Team targetTeam) {
        CombatCooldown cooldown = new CombatCooldown(30_000L, targetTeam);
        cooldown.addCooldown(team);
        cooldown.removalListener(t -> handleCooldownRemoval(team, targetTeam));

        team.getStorage().put(KeyEx.COMBAT_COOLDOWN_KEY, cooldown);
        UHCUtils.sendAlert("<red>Team #" + team.getId() + " has entered combat with Team #" + targetTeam.getId() + ".");
    }

    private void handleCooldownRemoval(Team team, Team targetTeam) {
        team.getStorage().remove(KeyEx.COMBAT_COOLDOWN_KEY);
        UHCUtils.sendAlert("<red>Team #" + team.getId() + " has left combat with Team #" + targetTeam.getId() + ".");

        if (scenarioService.isEnabled("Do Not Disturb")) {
            Player target = Bukkit.getPlayer(targetTeam.getMembers(false).getFirst());
            team.sendMessage(Message.DO_NOT_DISTURB_UNLINKED_WITH.replace(
                    "<linked>",
                    (gameService.getGame().getSetting().getTeamSize() > 1)
                            ? "Team #" + targetTeam.getId()
                            : target == null ? "null" : target.getName()));
        }
    }

    private void removeCombatCooldown(Team team) {
        CombatCooldown cooldown = team.getStorage().getOrThrow(KeyEx.COMBAT_COOLDOWN_KEY);
        Team opponentTeam = cooldown.getTeam();

        cooldown.removeCooldown(team);
        opponentTeam.getStorage().getOrThrow(KeyEx.COMBAT_COOLDOWN_KEY).removeCooldown(opponentTeam);

        team.getStorage().remove(KeyEx.COMBAT_COOLDOWN_KEY);
        opponentTeam.getStorage().remove(KeyEx.COMBAT_COOLDOWN_KEY);

        if (scenarioService.isEnabled("Do Not Disturb")) {
            sendUnlinkedMessage(team, opponentTeam);
            sendUnlinkedMessage(opponentTeam, team);
        }
    }

    private void sendUnlinkedMessage(Team team, Team opponentTeam) {
        Player target = Bukkit.getPlayer(opponentTeam.getMembers(false).getFirst());
        team.sendMessage(Message.DO_NOT_DISTURB_UNLINKED_WITH.replace(
                "<linked>",
                (gameService.getGame().getSetting().getTeamSize() > 1)
                        ? "Team #" + opponentTeam.getId()
                        : target == null ? "null" : target.getName()));
    }
}
