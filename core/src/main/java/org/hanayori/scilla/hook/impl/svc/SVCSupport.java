package org.hanayori.scilla.hook.impl.svc;

import org.hanayori.scilla.team.Team;

import java.util.UUID;

public interface SVCSupport {

    void joinTeamGroup(UUID playerId, Team team);

    void leaveTeamGroup(UUID playerId);

    void removeTeamGroup(int teamId);
}
