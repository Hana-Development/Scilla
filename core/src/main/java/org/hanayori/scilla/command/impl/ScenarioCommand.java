package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.command.annotation.Subcommand;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.scenario.Scenario;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.provider.menus.staff.ScenariosAdminMenu;
import org.hanayori.scilla.provider.menus.user.ScenariosMenu;

@Service
@RequiredArgsConstructor
@Command({"scenario", "scenarios", "scen"})
public class ScenarioCommand {

    private final GameService gameService;
    private final ScenarioService scenarioService;

    @Command({"scenario", "scenarios", "scen"})
    public void onHelp(CommandActor actor) {
        Player player = actor.asPlayer();
        new ScenariosMenu().open(player);
    }

    @Subcommand({"admin", "list"})
    @CommandPermission("scilla.command.scenario")
    public void onList(CommandActor actor) {
        Player player = actor.asPlayer();
        new ScenariosAdminMenu().open(player);
    }

    @Subcommand("toggle")
    @CommandPermission("scilla.command.scenario")
    public void onToggle(CommandActor actor, Scenario scenario) {
        if (scenario.isEnabled()) {
            scenarioService.disable(scenario, gameService, actor.sender(), true);
        } else {
            scenarioService.enable(scenario, gameService, actor.sender(), true);
        }
    }
}
