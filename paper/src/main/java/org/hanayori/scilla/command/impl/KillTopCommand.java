package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.UHCPlayer;
import org.hanayori.scilla.ui.dialog.KillTopDialog;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;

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

        List<KillTopDialog.Entry> topTen = gameService.getRegistry().getPlayers().keySet().stream()
                .map(uuid -> Map.entry(uuid, UHCPlayer.of(uuid).getGameKills()))
                .filter(entry -> entry.getValue() > 0)
                .sorted(Map.Entry.<UUID, Integer>comparingByValue().reversed())
                .limit(10)
                .map(entry -> new KillTopDialog.Entry(
                        Bukkit.getOfflinePlayer(entry.getKey()).getName(),
                        entry.getValue(),
                        UHCUtils.isAlive(entry.getKey())))
                .toList();

        KillTopDialog.open(player, topTen);
        player.playSound(player, Sound.BLOCK_NOTE_BLOCK_BIT, 1F, 1F);
    }
}
