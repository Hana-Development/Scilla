package org.hanayori.scilla.command.impl.team;

import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.command.CommandActor;
import org.hanayori.aster.command.annotation.Command;
import org.hanayori.aster.command.annotation.CommandPermission;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameSetting;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.Message;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;

@Service
@RequiredArgsConstructor
public class LookingForTeamCommand {

    private final GameService gameService;
    private final ScenarioService scenarioService;

    @Command({"lookforteam", "lft", "lookingforteam", "needteammate"})
    @CommandPermission("scilla.command.lft")
    public void onCommand(CommandActor actor) {
        Player player = actor.asPlayer();
        GameSetting setting = gameService.getGame().getSetting();
        GameRegistry registry = gameService.getRegistry();
        GameState gameState = registry.getState();
        if (setting.getTeamSize() == 1
                || scenarioService.isEnabled("Red vs Blue")
                || scenarioService.isEnabled("Love At First Sight")) {
            player.sendRichMessage(Message.TEAM_DISABLED);
            return;
        }

        if (gameState == GameState.ENDING || gameState == GameState.SCATTERING) {
            player.sendRichMessage(Message.WRONG_STATE);
            return;
        }

        int maxTeamSize = setting.getTeamSize();
        Team team = UHCUtils.getTeam(player);

        if (team == null) {
            sendLookingForTeamMessage(player);
        } else {
            if (team.getMembers(true).size() >= maxTeamSize) {
                player.sendRichMessage(Message.TEAM_FULL);
                return;
            }

            sendLookingForTeammateMessage(
                    player, maxTeamSize - team.getMembers(true).size());
        }
    }

    private void sendLookingForTeamMessage(Player player) {
        Component component = Component.text()
                .append(TextUtil.colorize(Message.CHAT_BAR))
                .appendNewline()
                .append(TextUtil.colorize("<#74D2ED><bold>Looking For Team!"))
                .appendNewline()
                .append(TextUtil.colorize("<#74D2ED>" + player.getName() + "<#607B89> is looking for a team!"))
                .appendNewline()
                .append(TextUtil.colorize("<gray>Click to invite this player <green>[Invite]"))
                .appendNewline()
                .append(TextUtil.colorize(Message.CHAT_BAR))
                .clickEvent(ClickEvent.runCommand("/team invite " + player.getName()))
                .hoverEvent(HoverEvent.showText(
                        Component.text("Click to invite this player to your team", NamedTextColor.GREEN)))
                .asComponent();

        Bukkit.getOnlinePlayers().forEach(online -> online.sendMessage(component));
    }

    private void sendLookingForTeammateMessage(Player player, int remainingSpots) {
        Component component = Component.text()
                .append(TextUtil.colorize(Message.CHAT_BAR))
                .appendNewline()
                .append(TextUtil.colorize("<#74D2ED><bold>Looking For Team!"))
                .appendNewline()
                .append(TextUtil.colorize("<#74D2ED>" + player.getName() + "<#607B89> is looking for <#74D2ED>"
                        + remainingSpots + "<#607B89> more teammate!"))
                .appendNewline()
                .append(TextUtil.colorize("<gray>Click to request to join this team <green>[Request]"))
                .appendNewline()
                .append(TextUtil.colorize(Message.CHAT_BAR))
                .clickEvent(ClickEvent.runCommand("/team request " + player.getName()))
                .hoverEvent(HoverEvent.showText(Component.text("Click to request to join", NamedTextColor.GREEN)))
                .asComponent();

        Bukkit.getOnlinePlayers().forEach(online -> online.sendMessage(component));
    }
}
