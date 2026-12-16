package org.hanayori.scilla.hook.impl.svc;

import de.maxhenkel.voicechat.api.BukkitVoicechatService;
import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EntitySoundPacketEvent;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.PacketEvent;
import de.maxhenkel.voicechat.api.events.PlayerConnectedEvent;
import de.maxhenkel.voicechat.api.events.StaticSoundPacketEvent;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.hook.PluginHook;
import org.hanayori.scilla.utils.UHCUtils;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Getter
@Slf4j
public class SVCHook implements PluginHook, VoicechatPlugin {

    @Inject
    @Getter(AccessLevel.NONE)
    private GameService gameService;

    @Inject
    @Getter(AccessLevel.NONE)
    private TeamService teamService;

    private final Map<Integer, Group> teamGroups = new ConcurrentHashMap<>();
    private volatile VoicechatServerApi serverApi;

    @Override
    public void register() {
        BukkitVoicechatService service =
                Scilla.getInstance().getServer().getServicesManager().load(BukkitVoicechatService.class);
        if (service != null) {
            service.registerPlugin(this);
        }
        log.info("Hooked 'Simple Voice Chat' for Voice Chat support.");
    }

    @Override
    public String getPluginId() {
        return Scilla.getInstance().getName();
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(VoicechatServerStartedEvent.class, this::onServerStarted);
        registration.registerEvent(PlayerConnectedEvent.class, this::onPlayerConnected);
        registration.registerEvent(EntitySoundPacketEvent.class, this::onSpectatorSpeak);
        registration.registerEvent(StaticSoundPacketEvent.class, this::onSpectatorSpeak);
    }

    public void onServerStarted(VoicechatServerStartedEvent event) {
        this.serverApi = event.getVoicechat();
    }

    public void onPlayerConnected(PlayerConnectedEvent event) {
        if (serverApi == null || !isTeamGame()) return;

        UUID uuid = event.getConnection().getPlayer().getUuid();
        Player player = Bukkit.getPlayer(uuid);
        if (player == null) return;

        Team team = UHCUtils.getTeam(player);
        if (team != null && teamService.getTeams().containsKey(team.getId())) {
            event.getConnection().setGroup(getOrCreateTeamGroup(team));
        }
    }

    public void onSpectatorSpeak(PacketEvent<?> event) {
        VoicechatConnection senderConn = event.getSenderConnection();
        VoicechatConnection receiverConn = event.getReceiverConnection();
        if (senderConn == null || receiverConn == null) return;

        UUID senderId = senderConn.getPlayer().getUuid();
        UUID receiverId = receiverConn.getPlayer().getUuid();

        if (!UHCUtils.isAlive(senderId) && UHCUtils.isAlive(receiverId)) {
            event.cancel();
        }
    }

    public void joinTeamGroup(UUID playerId, Team team) {
        if (serverApi == null || !isTeamGame()) return;

        VoicechatConnection connection = serverApi.getConnectionOf(playerId);
        if (connection == null) return;

        connection.setGroup(getOrCreateTeamGroup(team));
    }

    public void leaveTeamGroup(UUID playerId) {
        if (serverApi == null) return;

        VoicechatConnection connection = serverApi.getConnectionOf(playerId);
        if (connection == null) return;

        connection.setGroup(null);
    }

    public void removeTeamGroup(int teamId) {
        Group group = teamGroups.remove(teamId);
        if (group != null && serverApi != null) {
            serverApi.removeGroup(group.getId());
        }
    }

    private Group getOrCreateTeamGroup(Team team) {
        return teamGroups.compute(team.getId(), (id, existing) -> {
            if (existing != null && serverApi.getGroup(existing.getId()) != null) {
                return existing;
            }

            return serverApi
                    .groupBuilder()
                    .setName("Team #" + id)
                    .setPassword(UUID.randomUUID().toString())
                    .setType(Group.Type.NORMAL)
                    .setPersistent(false)
                    .build();
        });
    }

    private boolean isTeamGame() {
        return gameService.getGame().getSetting().getTeamSize() > 1;
    }
}
