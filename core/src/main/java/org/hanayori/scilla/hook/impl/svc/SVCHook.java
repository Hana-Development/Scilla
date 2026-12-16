package org.hanayori.scilla.hook.impl.svc;

import lombok.extern.slf4j.Slf4j;
import org.hanayori.scilla.hook.PluginHook;
import org.hanayori.scilla.team.Team;

import java.util.UUID;

@Slf4j
public class SVCHook implements PluginHook, SVCSupport {

    private SVCSupport delegate;

    @Override
    public void register() {
        ScillaVoicechatPlugin plugin = new ScillaVoicechatPlugin();
        plugin.register();
        this.delegate = plugin;
        log.info("Hooked 'Simple Voice Chat' for Voice Chat support.");
    }

    @Override
    public void joinTeamGroup(UUID playerId, Team team) {
        if (delegate != null) {
            delegate.joinTeamGroup(playerId, team);
        }
    }

    @Override
    public void leaveTeamGroup(UUID playerId) {
        if (delegate != null) {
            delegate.leaveTeamGroup(playerId);
        }
    }

    @Override
    public void removeTeamGroup(int teamId) {
        if (delegate != null) {
            delegate.removeTeamGroup(teamId);
        }
    }
}
