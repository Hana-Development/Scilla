package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.provider.menus.staff.configuration.ConfigMenu;

@Service
@RequiredArgsConstructor
public class ConfigCommand {

    private final GameService gameService;

    @Command({"config", "uhcconfig", "configuration", "uhcconfiguration"})
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        new ConfigMenu(gameService.getGame().getSetting()).open(player);
    }
}
