package org.hanayori.scilla.listener;

import lombok.RequiredArgsConstructor;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.utils.Message;
import org.hanayori.aster.util.text.TextUtil;

@Service
@RequiredArgsConstructor
public class WhitelistListener implements Listener {

    private final GameService gameService;

    @EventHandler
    public void onAsyncPlayerPreLogin(AsyncPlayerPreLoginEvent event) {
        GameRegistry registry = gameService.getRegistry();
        GameState state = registry.getState();

        String message = null;
        if (state == GameState.SCATTERING) {
            message = Message.LOGIN_DISALLOW_SCATTER;
        } else if (state == GameState.ENDING) {
            message = Message.LOGIN_DISALLOW_END;
        } else if (registry.isWhitelist() && !registry.getWhitelistPlayers().contains(event.getName())) {
            message = Message.LOGIN_DISALLOW_WHITELIST;
        }

        if (message != null) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, TextUtil.colorize(message));
            return;
        }

        event.allow();
    }
}
