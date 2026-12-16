package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.profile.Stats;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.AbstractMap;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class KillTopCommand {

    private final GameService gameService;

    @Command({"kt", "killtop", "tk", "topkill"})
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        GameState gameState = gameService.getRegistry().getState();

        if (gameState == GameState.LOBBY || gameState == GameState.SCATTERING) {
            player.sendRichMessage(Message.WRONG_STATE);
            return;
        }

        player.sendRichMessage(Message.CHAT_BAR);
        player.sendRichMessage("<#607B89>Top 10 Kills: ");
        player.sendRichMessage(" ");

        Collection<UUID> uuids = gameService.getRegistry().getPlayers().keySet();
        List<UUID> topTen = uuids.stream()
                .map(uuid -> new AbstractMap.SimpleEntry<>(uuid, this.getGameKills(uuid)))
                .filter(entry -> entry.getValue() > 0)
                .sorted(Map.Entry.<UUID, Integer>comparingByValue().reversed())
                .limit(10)
                .map(Map.Entry::getKey)
                .toList();

        for (UUID uuid : topTen) {
            int kills = this.getGameKills(uuid);
            String name = Bukkit.getOfflinePlayer(uuid).getName();
            String message = "<gray>- " + (UHCUtils.isAlive(uuid) ? "<green>" : "<red>") + name
                    + "<gray>: <#74D2ED>" + kills + " Kills";
            player.sendRichMessage(message);
        }

        player.sendRichMessage(Message.CHAT_BAR);
    }

    private int getGameKills(UUID uuid) {
        return Metadata.provideForPlayer(uuid)
                .getOrDefault(KeyEx.GAME_KILLS_KEY, new Stats())
                .getAmount();
    }
}
