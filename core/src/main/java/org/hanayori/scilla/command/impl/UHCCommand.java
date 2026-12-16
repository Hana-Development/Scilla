package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.World;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.api.customitem.CustomItem;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.provider.menus.staff.SettingsMenu;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.TeamEx;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Command({"uhc", "game"})
@CommandPermission("scilla.command.uhc")
public class UHCCommand {

    private final GameService gameService;
    private final ScenarioService scenarioService;
    private final ProfileService profileService;
    private final ICustomItemRegistry customItemRegistry;
    private final MainConfig mainConfig;

    @Command({"uhc", "game"})
    public void onHelp(CommandActor actor) {
        actor.reply(Message.CHAT_BAR);
        actor.reply("<#74D2ED>/uhc host <player> <gray>- <white>Set or remove game's host");
        actor.reply("<#74D2ED>/uhc settings <gray>- <white>Open main uhc settings");
        actor.reply("<#74D2ED>/uhc setspawn <gray>- <white>Set main lobby spawn");
        actor.reply("<#74D2ED>/uhc checkbp <player> <gray>- <white>Open player's team backpack");
        actor.reply("<#74D2ED>/uhc clearlag <gray>- <white>Kill all animals and monster");
        actor.reply("<#74D2ED>/uhc customitem <item> <gray>- <white>Give yourself a customcraft");
        actor.reply("<#74D2ED>/uhc forcepvp <gray>- <white>Force pvp to be enabled");
        actor.reply("<#74D2ED>/uhc forcefinalheal <gray>- <white>Force final heal to be executed");
        actor.reply(Message.CHAT_BAR);
    }

    @Subcommand("settings")
    public void onSetting(CommandActor actor) {
        Player player = actor.asPlayer();
        new SettingsMenu().open(player);
    }

    @Subcommand({"setspawn", "setlobby"})
    public void onSetSpawn(CommandActor actor) {
        Player player = actor.asPlayer();
        mainConfig.setLobbyLocation(player.getLocation().clone());
        mainConfig.save();
        player.sendRichMessage(Message.SET_SPAWN);
    }

    @Subcommand("clearlag")
    public void onClearLag(CommandActor actor) {
        Player player = actor.asPlayer();
        World world = player.getWorld();

        for (Entity entity : world.getEntities()) {
            if (entity instanceof Monster || entity instanceof Animals) {
                entity.remove();
            }
        }

        player.sendRichMessage(Message.CLEAR_LAG.replace("<world>", world.getName()));
    }

    @Subcommand("checkbp")
    public void onCheckBp(CommandActor actor, Player target) {
        Player player = actor.asPlayer();
        if (gameService.getGame().getSetting().getTeamSize() == 1) {
            player.sendRichMessage(Message.TEAM_DISABLED);
            return;
        }

        Team team = UHCUtils.getTeam(target);
        if (team == null) {
            player.sendRichMessage(Message.TEAM_NOT_FOUND);
            return;
        }

        player.openInventory(team.getStorage().getOrThrow(TeamEx.TEAM_INVENTORY));
    }

    @Subcommand("host")
    public void onHost(CommandActor actor, Player target) {
        Player player = actor.asPlayer();
        GameRegistry registry = gameService.getRegistry();
        UUID uuid = target.getUniqueId();

        if (registry.getHost() == null) {
            registry.setHost(profileService.getProfile(uuid));
            player.sendRichMessage(Message.HOST_SET_HOST.replace("<target>", target.getName()));
        } else {
            if (registry.getHost().getUniqueId().equals(uuid)) {
                registry.setHost(null);
                player.sendRichMessage(Message.HOST_REMOVE_HOST.replace("<target>", target.getName()));
            } else {
                player.sendRichMessage(Message.HOST_ALREADY_HAVE_HOST.replace(
                        "<host>", registry.getHost().getName()));
            }
        }
    }

    @Subcommand("customitem")
    public void onCustomItem(CommandActor actor, CustomItem item) {
        Player player = actor.asPlayer();
        if (gameService.getRegistry().getState() != GameState.INGAME) {
            player.sendRichMessage(Message.WRONG_STATE);
            return;
        }

        if (!scenarioService.isEnabled("Custom Craft")) {
            player.sendRichMessage(Message.SCENARIO_NOT_ENABLED.replace("<scenario>", "Custom Craft"));
            return;
        }

        player.getInventory().addItem(customItemRegistry.createResult(item));
        player.sendRichMessage("<green>You received x1 " + item.getName() + "!");
    }

    @Subcommand("forcepvp")
    public void onForcePvp(CommandActor actor) {
        Player player = actor.asPlayer();
        if (gameService.getRegistry().isPvpEnabled()) {
            player.sendRichMessage("<red>PvP is already enabled!");
            return;
        }

        gameService.endGracePeriod();
    }

    @Subcommand("forcefinalheal")
    public void onForceFinalHeal(CommandActor actor) {
        Player player = actor.asPlayer();
        if (gameService.getRegistry().isFinalHealHappened()) {
            player.sendRichMessage("<red>Final Heal is already happened!");
            return;
        }

        gameService.executeFinalHeal();
    }
}
