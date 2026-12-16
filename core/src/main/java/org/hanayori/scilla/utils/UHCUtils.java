package org.hanayori.scilla.utils;

import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.component.PreInit;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.profile.Stats;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.hook.impl.svc.SVCHook;
import org.hanayori.scilla.kit.Kit;
import org.hanayori.scilla.kit.KitService;
import org.hanayori.scilla.scenario.impl.NoCleanScenario;
import org.hanayori.scilla.utils.cooldown.CombatCooldown;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Service
@Slf4j
public class UHCUtils {

    private static UHCUtils instance;

    @Inject
    private GameService gameService;

    @Inject
    private ScenarioService scenarioService;

    @Inject
    private KitService kitService;

    @Inject
    private PluginHookService pluginHookService;

    @PreInit
    public void onPreInit() {
        instance = this;
    }

    public static boolean isAlive(UUID uuid) {
        return Boolean.TRUE.equals(instance.gameService.getRegistry().getPlayers().get(uuid));
    }

    public static String getGameType() {
        ScenarioService scenarioService = instance.scenarioService;
        GameService gameService = instance.gameService;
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

    public static void sendAlert(String message) {
        String formatted = message;
        Bukkit.getConsoleSender().sendRichMessage(formatted);
        for (UUID uuid : instance.gameService.getRegistry().getSpectators()) {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null && player.hasPermission("scilla.alerts")) {
                player.sendRichMessage(formatted);
            }
        }
    }

    public static void giveStarterItem(Player player) {
        KitService kitService = instance.kitService;
        boolean isRandomKit = kitService.isRandom();
        Kit kit = !isRandomKit ? kitService.getDefaultKit() : kitService.getRandomKit();
        if (kit == null) {
            log.error("Kit not found");
            return;
        }

        player.getInventory().setArmorContents(kit.getArmors());
        player.getInventory().setContents(kit.getItems());
    }

    @SuppressWarnings("DataFlowIssue")
    public static Location getCenter() {
        GameRegistry registry = instance.gameService.getRegistry();
        World world = Bukkit.getWorld(registry.getUhcWorld());
        int highestY = world.getHighestBlockYAt(0, 0);
        return new Location(world, 0, highestY + 10, 0);
    }

    public static void dropItem(Location location, ItemStack item) {
        Location dropLocation = location.add(0.5, 0.5, 0.5);
        World world = dropLocation.getWorld();

        if (world != null) {
            world.dropItem(dropLocation, item);
        }
    }

    @SuppressWarnings("DataFlowIssue")
    public static void spawnXpOrb(Location location, int quantity) {
        ExperienceOrb orb = (ExperienceOrb) location.getWorld().spawnEntity(location, EntityType.EXPERIENCE_ORB);
        orb.setExperience(quantity);
    }

    public static boolean hasNoClean(Player player) {
        return Metadata.provideForPlayer(player).getOrNull(NoCleanScenario.NO_CLEAN_KEY) != null;
    }

    public static boolean isInCombat(Team team) {
        return team.getStorage().getOrNull(KeyEx.COMBAT_COOLDOWN_KEY) != null;
    }

    public static boolean isCombatWith(@NotNull Team team, Team target) {
        CombatCooldown cooldown = team.getStorage().getOrNull(KeyEx.COMBAT_COOLDOWN_KEY);
        return cooldown != null && cooldown.getTeam().isSame(target);
    }

    public static Team getTeam(Player player) {
        return Metadata.provideForPlayer(player).getOrNull(KeyEx.TEAM_KEY);
    }

    public static void setTeam(Player player, Team team) {
        if (team == null) {
            Metadata.provideForPlayer(player).remove(KeyEx.TEAM_KEY);
        } else {
            Metadata.provideForPlayer(player).put(KeyEx.TEAM_KEY, team);
        }

        SVCHook svcHook = instance.pluginHookService.getSvcHook();
        if (svcHook != null) {
            if (team == null) {
                svcHook.leaveTeamGroup(player.getUniqueId());
            } else {
                svcHook.joinTeamGroup(player.getUniqueId(), team);
            }
        }
    }

    public static boolean isSameTeam(Player player, Player target) {
        return getTeam(player).isSame(getTeam(target));
    }

    public static int getGameKills(Player player) {
        Stats stats = Metadata.provideForPlayer(player).getOrNull(KeyEx.GAME_KILLS_KEY);
        return stats != null ? stats.getAmount() : 0;
    }

    public static void increaseGameKills(Player player) {
        var metadata = Metadata.provideForPlayer(player);
        Stats stats = metadata.getOrNull(KeyEx.GAME_KILLS_KEY);
        if (stats == null) {
            stats = new Stats();
            metadata.put(KeyEx.GAME_KILLS_KEY, stats);
        }
        stats.increase();
    }
}
