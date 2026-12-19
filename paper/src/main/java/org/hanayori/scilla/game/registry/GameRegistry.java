package org.hanayori.scilla.game.registry;

import lombok.Getter;
import lombok.Setter;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.task.AbstractScheduleTask;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Utilities;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Getter
@Setter
public class GameRegistry {

    private final Map<UUID, CombatLogger> combatLoggers = new ConcurrentHashMap<>();
    private final Map<UUID, Boolean> players = new ConcurrentHashMap<>();

    private volatile List<UUID> playersToScatter = new CopyOnWriteArrayList<>();
    private volatile List<UUID> playersScattered = new CopyOnWriteArrayList<>();
    private volatile List<String> whitelistPlayers;

    private volatile GameState state;

    private volatile String uhcWorld;
    private volatile String netherWorld;

    private volatile boolean clearChat;
    private volatile boolean worldLoaded;
    private volatile boolean chatMuted;
    private volatile boolean pvpEnabled;
    private volatile boolean damage;
    private volatile boolean finalHealHappened;
    private volatile boolean firstShrunk;
    private volatile boolean canShrink;
    private volatile boolean whitelist;

    private volatile Profile host;
    private volatile Team winner;

    private ZoneId zoneId;

    private volatile AbstractScheduleTask borderTask;
    private volatile AbstractScheduleTask gameTask;
    private volatile AbstractScheduleTask startTask;
    private volatile AbstractScheduleTask lastCountdownTask;
    private volatile AbstractScheduleTask rebootTask;

    public GameRegistry(MainConfig config) {
        this.state = GameState.LOBBY;

        this.uhcWorld = config.getWorld().getGame();
        this.netherWorld = config.getWorld().getNether();

        this.clearChat = config.isClearChatOnStart();
        this.worldLoaded = config.getWorld().isLoaded();
        this.chatMuted = false;
        this.pvpEnabled = false;
        this.damage = false;
        this.finalHealHappened = false;
        this.firstShrunk = false;
        this.canShrink = true;
        this.whitelist = config.getWhiteList().isEnabledWhitelist();
        this.whitelistPlayers = config.getWhiteList().getPlayers();

        this.zoneId = ZoneId.of(config.getTimeZone());
    }

    public List<UUID> getAlivePlayers() {
        return this.players.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .toList();
    }

    public List<UUID> getSpectators() {
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getUniqueId)
                .filter(uniqueId -> !this.players.getOrDefault(uniqueId, false))
                .toList();
    }

    public String getHostName() {
        if (this.host == null) {
            return "NONE";
        } else {
            return this.host.getName();
        }
    }

    public void setWhitelist(CommandSender sender, boolean enabled) {
        this.whitelist = enabled;

        String player = sender instanceof Player ? sender.getName() : "Console";
        if (enabled) {
            Utilities.broadcast(Message.WHITELIST_ON.replace("<player>", player));
        } else {
            Utilities.broadcast(Message.WHITELIST_OFF.replace("<player>", player));
        }
    }
}
