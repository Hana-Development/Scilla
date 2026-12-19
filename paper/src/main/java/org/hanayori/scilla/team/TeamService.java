package org.hanayori.scilla.team;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.team.invitation.TeamInvitation;
import org.hanayori.scilla.team.invitation.TeamInvitationCooldown;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.hook.impl.svc.SVCSupport;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final ProfileService profileService;
    private final PluginHookService pluginHookService;

    private AtomicInteger counter;

    @Getter
    private Map<Integer, Team> teams;

    @Getter
    private List<TeamInvitation> invitations;

    @Getter
    private TeamInvitationCooldown invitationCooldown;

    @PostInit
    public void onPostInit() {
        this.counter = new AtomicInteger(0);
        this.teams = new ConcurrentHashMap<>();
        this.invitations = new CopyOnWriteArrayList<>();
        this.invitationCooldown = new TeamInvitationCooldown(30_000L, invitation -> {
            invitations.remove(invitation);
            if (!invitation.isFinished()) {
                invitation
                        .getInviter()
                        .sendRichMessage("<red>The team invite send to "
                                + invitation.getInvited().getName() + " has been expired!");
                invitation
                        .getInvited()
                        .sendRichMessage("<red>The team invite from "
                                + invitation.getInviter().getName() + " has been expired!");
            }
        });
    }

    public Team createTeam(Player player) {
        return createTeam(counter.getAndIncrement(), player);
    }

    public Team createTeam(int id, Player player) {
        if (teams.containsKey(id)) {
            return null;
        }
        return registerTeam(id, player);
    }

    public void deleteTeam(Team team) {
        team.getMembers(false).forEach(uuid -> {
            Player player = Bukkit.getPlayer(uuid);
            if (player != null) {
                UHCUtils.setTeam(player, null);
            }
        });

        teams.remove(team.getId());

        SVCSupport svcHook = pluginHookService.getSvcHook();
        if (svcHook != null) {
            svcHook.removeTeamGroup(team.getId());
        }
    }

    private Team registerTeam(int id, Player player) {
        Profile profile = profileService.getProfile(player.getUniqueId());
        Team team = new Team(id, profile);
        UHCUtils.setTeam(player, team);
        player.sendRichMessage(Message.TEAM_CREATE);
        return team;
    }
}
