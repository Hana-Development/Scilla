package org.hanayori.scilla.team.invitation;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.aster.util.text.TextUtil;

@Getter
@RequiredArgsConstructor
public class TeamInvitation {

    private final Player inviter;
    private final Player invited;
    private final Team team;

    private boolean finished = false;

    public void send() {
        Scilla.getService(TeamService.class).getInvitationCooldown().addCooldown(this);
        inviter.sendRichMessage(Message.TEAM_INVITE_SEND
                .replace("<invited>", invited.getName())
                .replace("<inviter>", inviter.getName()));

        Component component = Component.text()
                .append(TextUtil.colorize(Message.TEAM_INVITE_RECEIVED
                        .replace("<invited>", invited.getName())
                        .replace("<inviter>", inviter.getName())))
                .clickEvent(ClickEvent.runCommand("/team accept " + inviter.getName()))
                .hoverEvent(Component.text("Click to join", NamedTextColor.GREEN))
                .asComponent();

        invited.sendMessage(component);
    }

    public void accept() {
        if (!Scilla.getService(TeamService.class).getInvitationCooldown().isCooldown(this)) {
            invited.sendRichMessage(Message.TEAM_JOIN_FAILED);
            return;
        }

        finished = true;
        team.addMember(invited);
    }
}
