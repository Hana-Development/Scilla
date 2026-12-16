package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.provider.menus.user.recipes.ItemRecipeMenu;
import org.hanayori.scilla.utils.Message;

@Service
@RequiredArgsConstructor
public class RecipeCommand {

    private final GameService gameService;
    private final ScenarioService scenarioService;

    @Command({"recipe", "recipes"})
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        if (!scenarioService.isEnabled("Custom Craft")) {
            player.sendRichMessage(Message.SCENARIO_NOT_ENABLED.replace("<scenario>", "Custom Craft"));
            return;
        }

        if (gameService.getRegistry().getState() != GameState.INGAME) {
            player.sendRichMessage(Message.WRONG_STATE);
            return;
        }

        new ItemRecipeMenu().open(player);
    }
}
