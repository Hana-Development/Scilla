package org.hanayori.scilla.listener;

import io.papermc.paper.event.player.AsyncChatEvent;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameSetting;
import org.hanayori.scilla.game.registry.GameRegistry;
import org.hanayori.scilla.metadata.MetaStorage;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.hook.impl.rank.RankHook;
import org.hanayori.scilla.utils.KeyEx;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Metadata;
import org.hanayori.scilla.utils.Permission;
import org.hanayori.scilla.utils.TeamEx;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.utils.UHCUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.UUID;

@DependsOn(ConfigService.class)
@Service
@RequiredArgsConstructor
public class ChatListener implements Listener {

    private final GameService gameService;
    private final PluginHookService pluginHookService;
    private final MainConfig mainConfig;

    private String teamPrefix;
    private String hostPrefix;
    private String modPrefix;

    private boolean chatFormat;

    private String normalFormat;
    private String teamFormat;
    private String spectatorFormat;

    @PostInit
    public void onPostInit() {
        this.teamPrefix = mainConfig.getChatPrefix().getTeamPrefix();
        this.hostPrefix = mainConfig.getChatPrefix().getHostPrefix();
        this.modPrefix = mainConfig.getChatPrefix().getModPrefix();

        this.chatFormat = mainConfig.getChatFormat().isEnabled();

        this.normalFormat = mainConfig.getChatFormat().getNormal();
        this.teamFormat = mainConfig.getChatFormat().getTeam();
        this.spectatorFormat = mainConfig.getChatFormat().getSpectator();
    }

    @EventHandler
    public void onAsyncChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        GameRegistry registry = gameService.getRegistry();
        MetaStorage meta = Metadata.provideForPlayer(player);

        if (handleTeamChat(event, meta)) return;
        if (handleMutedChat(event, player, registry)) return;

        handleGlobalChat(event, player, uuid, registry);
    }

    private boolean handleTeamChat(AsyncChatEvent event, MetaStorage meta) {
        boolean isTeamChat = meta.getOrDefault(TeamEx.TEAM_CHAT, false);
        if (!isTeamChat) {
            return false;
        }

        Team team = meta.getOrNull(KeyEx.TEAM_KEY);
        if (team != null && gameService.getGame().getSetting().getTeamSize() != 1) {
            if (chatFormat) {
                setChatFormat(event, teamFormat);
            }

            event.viewers().clear();
            team.getMembers(false).stream()
                    .map(Bukkit::getPlayer)
                    .filter(Objects::nonNull)
                    .forEach(event.viewers()::add);

            return true;
        }

        meta.put(TeamEx.TEAM_CHAT, false);
        return false;
    }

    private boolean handleMutedChat(AsyncChatEvent event, Player player, GameRegistry registry) {
        if (!registry.isChatMuted()) {
            return false;
        }

        if (!player.hasPermission(Permission.HOST_PERMISSION)) {
            event.setCancelled(true);
            player.sendRichMessage(Message.CHAT_DISABLED);
            return true;
        }

        return false;
    }

    private void handleGlobalChat(AsyncChatEvent event, Player player, UUID uuid, GameRegistry registry) {
        boolean isSpectator = !player.hasPermission(Permission.HOST_PERMISSION) && !UHCUtils.isAlive(uuid);
        if (chatFormat) {
            setChatFormat(event, isSpectator ? spectatorFormat : normalFormat);
        }

        if (isSpectator) {
            event.viewers().clear();
            registry.getSpectators().stream()
                    .map(Bukkit::getPlayer)
                    .filter(Objects::nonNull)
                    .forEach(event.viewers()::add);
        }
    }

    private void setChatFormat(AsyncChatEvent event, @NotNull String format) {
        Player player = event.getPlayer();
        UUID uuid = player.getUniqueId();
        RankHook rank = pluginHookService.getRankHook();

        String prefix = "";
        GameSetting setting = gameService.getGame().getSetting();
        if (setting.getTeamSize() > 1) {
            Team team = UHCUtils.getTeam(player);
            if (team != null) {
                prefix = teamPrefix.replace("<id>", String.valueOf(team.getId()));
            }
        } else if (!UHCUtils.isAlive(uuid)) {
            GameRegistry registry = gameService.getRegistry();
            if (registry.getHost() != null && registry.getHost().getUniqueId().equals(uuid)) {
                prefix = hostPrefix;
            } else if (player.hasPermission(Permission.HOST_PERMISSION)) {
                prefix = modPrefix;
            }
        }

        String rankPrefix = rank.getRankPrefix(uuid);
        String rankColor = rank.getRankColor(uuid);
        String rankSuffix = rank.getRankSuffix(uuid);

        String formatted = pluginHookService.replace(
                player,
                format.replace("<prefix>", prefix + rankPrefix)
                        .replace("<player>", rankColor + player.getName())
                        .replace("<suffix>", rankSuffix));

        event.renderer((source, sourceDisplayName, message, viewer) ->
                TextUtil.colorize(formatted, Placeholder.component("message", message)));
    }
}
