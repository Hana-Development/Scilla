package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.UHCPlayer;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.hook.impl.svc.SVCSupport;
import org.hanayori.scilla.kit.Kit;
import org.hanayori.scilla.kit.KitService;
import org.hanayori.scilla.utils.cooldown.CombatCooldown;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@UtilityClass
@Slf4j
public class UHCUtils {

    @Inject
    private GameService gameService;

    @Inject
    private ScenarioService scenarioService;

    @Inject
    private KitService kitService;

    @Inject
    private PluginHookService pluginHookService;

    public boolean isAlive(UUID uuid) {
        return Boolean.TRUE.equals(gameService.getRegistry().getPlayers().get(uuid));
    }

    public String getGameType() {
        String redVsBlue = "Red vs Blue";
        if (scenarioService.isEnabled("Love At First Sight")) {
            return "LAFS";
        }

        if (scenarioService.isEnabled(redVsBlue)) {
            return redVsBlue;
        }

        if (gameService.getGame().getSetting().getTeamSize() > 1) {
            return "To" + gameService.getGame().getSetting().getTeamSize();
        }

        return "FFA";
    }

    public void sendAlert(String message) {
        Bukkit.getConsoleSender().sendRichMessage(message);
        for (UUID uuid : gameService.getRegistry().getSpectators()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.hasPermission("scilla.alerts")) {
                player.sendRichMessage(message);
            }
        }
    }

    public void giveStarterItem(Player player) {
        boolean isRandomKit = kitService.isRandom();
        Kit kit = !isRandomKit ? kitService.getDefaultKit() : kitService.getRandomKit();
        if (kit == null) {
            log.error("Kit not found");
            return;
        }

        player.getInventory().setArmorContents(kit.getArmors());
        player.getInventory().setContents(kit.getItems());
    }

    /** Height of the block at 0, 0. Only used by threads that do not own that chunk, see {@link #getCenter()}. */
    private volatile int centerY = 100;

    public void refreshCenter() {
        World world = Bukkit.getWorld(gameService.getRegistry().getUhcWorld());
        if (world != null) {
            Utilities.highestBlockY(world, 0, 0).thenAccept(y -> centerY = y);
        }
    }

    @SuppressWarnings("DataFlowIssue")
    public Location getCenter() {
        World world = Bukkit.getWorld(gameService.getRegistry().getUhcWorld());
        if (Bukkit.isOwnedByCurrentRegion(world, 0, 0)) {
            centerY = world.getHighestBlockYAt(0, 0);
        } else {
            refreshCenter();
        }
        return new Location(world, 0, centerY + 10, 0);
    }

    public void dropItem(Location location, ItemStack item) {
        Location dropLocation = location.add(0.5, 0.5, 0.5);
        World world = dropLocation.getWorld();

        if (world != null) {
            world.dropItem(dropLocation, item);
        }
    }

    public void spawnXpOrb(Location location, int quantity) {
        ExperienceOrb orb = (ExperienceOrb) location.getWorld().spawnEntity(location, EntityType.EXPERIENCE_ORB);
        orb.setExperience(quantity);
    }

    public boolean isInCombat(Team team) {
        return team.getCombatCooldown() != null;
    }

    public boolean isCombatWith(@NotNull Team team, Team target) {
        CombatCooldown cooldown = team.getCombatCooldown();
        return cooldown != null && cooldown.getTeam().isSame(target);
    }

    public Team getTeam(Player player) {
        return UHCPlayer.of(player).getTeam();
    }

    public void setTeam(Player player, Team team) {
        UHCPlayer.of(player).setTeam(team);

        SVCSupport svcHook = pluginHookService.getSvcHook();
        if (svcHook != null) {
            if (team == null) {
                svcHook.leaveTeamGroup(player.getUniqueId());
            } else {
                svcHook.joinTeamGroup(player.getUniqueId(), team);
            }
        }
    }

    public boolean isSameTeam(Player player, Player target) {
        return getTeam(player).isSame(getTeam(target));
    }

    public int getGameKills(Player player) {
        return UHCPlayer.of(player).getGameKills();
    }

    public void increaseGameKills(Player player) {
        UHCPlayer uhcPlayer = UHCPlayer.of(player);
        synchronized (uhcPlayer) {
            uhcPlayer.setGameKills(uhcPlayer.getGameKills() + 1);
        }
    }
}
