package org.hanayori.scilla.command.impl;

import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameSetting;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.manager.border.BorderService;
import org.hanayori.scilla.task.BorderTask;
import org.hanayori.scilla.utils.Message;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BorderCommand {

    private final GameService gameService;
    private final BorderService borderService;

    private Set<Integer> allowedSizes;

    @PostInit
    public void onPostInit() {
        this.allowedSizes =
                Arrays.stream(borderService.getAllowedBorderSizes()).boxed().collect(Collectors.toSet());
    }

    @Command({"border", "uhcborder"})
    @CommandPermission("scilla.command.border")
    public void onCommand(CommandActor actor, int size) {
        Player player = actor.asPlayer();
        GameRegistry registry = gameService.getRegistry();
        GameSetting setting = gameService.getGame().getSetting();

        if (!isSizeValid(size, setting.getBorderSize())) {
            player.sendRichMessage(Message.BORDER_FORCE_SHRINK_INVALID);
            return;
        }

        BorderTask borderTask = (BorderTask) registry.getBorderTask();
        int shrinkTime = registry.isFirstShrunk() ? 11 : (setting.getFirstShrink() * 60) - 11;
        borderTask.setSeconds(shrinkTime);
        borderTask.setForceShrink(true);
        borderTask.setSize(size);

        player.sendRichMessage(Message.BORDER_FORCE_SHRINK_SHRUNK.replace("<size>", String.valueOf(size)));
    }

    private boolean isSizeValid(int size, int currentBorderSize) {
        return size < currentBorderSize && allowedSizes.contains(size);
    }
}
