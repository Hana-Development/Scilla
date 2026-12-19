package org.hanayori.scilla.announce;

import com.google.common.io.ByteArrayDataOutput;
import com.google.common.io.ByteStreams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.util.BungeeUtil;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.MessageConfig;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.task.AbstractScheduleTask;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.UnaryOperator;

/**
 * Announces the game to every player on the proxy through its built-in BungeeCord messaging channel.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AnnounceService {

    private static final long COOLDOWN_MILLIS = 30_000L;
    // Keeps timer drift from skipping auto announcements set exactly one cooldown apart.
    private static final long AUTO_TOLERANCE_MILLIS = 5_000L;
    private static final long PROXY_TIMEOUT_SECONDS = 3L;

    private final GameService gameService;
    private final MainConfig mainConfig;
    private final MessageConfig messageConfig;

    // Shared by all attempts, so a late reply to an earlier request still counts.
    private final CompletableFuture<String> serverName = new CompletableFuture<>();

    private volatile long lastAnnounce;

    @PostInit
    public void onPostInit() {
        BungeeUtil.registerChannel(Scilla.getInstance());
    }

    /**
     * @return the milliseconds until the next announcement is allowed, 0 or less if it is allowed now
     */
    public long getRemainingCooldown() {
        return lastAnnounce + COOLDOWN_MILLIS - System.currentTimeMillis();
    }

    /**
     * Announces the game through {@code carrier}'s connection.
     *
     * @return completes exceptionally if the proxy didn't respond
     */
    public CompletableFuture<Void> announce(Player carrier) {
        lastAnnounce = System.currentTimeMillis();
        AbstractScheduleTask startTask = gameService.getRegistry().getStartTask();
        String time = startTask != null && startTask.getSeconds() > 0
                ? TimeFormatUtils.formatTime(startTask.getSeconds())
                : null;
        if (!serverName.isDone()) {
            BungeeUtil.getServerName(Scilla.getInstance(), carrier).thenAccept(serverName::complete);
        }
        return serverName.copy()
                .orTimeout(PROXY_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .thenAccept(server -> {
                    Component message = joinMessage(
                            mainConfig.getAnnounce(),
                            messageConfig.getPrefix(),
                            gameService.getRegistry().getHostName(),
                            server,
                            time);
                    carrier.sendPluginMessage(
                            Scilla.getInstance(), BungeeUtil.CHANNEL, broadcastPayload(message));
                })
                .whenComplete((ignored, error) -> {
                    if (error != null) lastAnnounce = 0L; // Allow an immediate retry.
                });
    }

    /**
     * Called every second of the start countdown; announces if the config asks for it at {@code secondsLeft}.
     */
    public void tickCountdown(int secondsLeft) {
        if (!isAutoDue(
                mainConfig.getAnnounce().getAuto(),
                secondsLeft,
                gameService.getRegistry().isWhitelist(),
                getRemainingCooldown())) {
            return;
        }

        Bukkit.getOnlinePlayers().stream().findFirst().ifPresent(carrier -> announce(carrier)
                .exceptionally(error -> {
                    log.warn("Auto announce failed, the proxy didn't respond. Is BungeeCord plugin messaging enabled?");
                    return null;
                }));
    }

    static boolean isAutoDue(
            MainConfig.ProxyAnnounce.Auto auto, int secondsLeft, boolean whitelist, long remainingCooldown) {
        return auto.isEnabled()
                && !whitelist
                && remainingCooldown <= AUTO_TOLERANCE_MILLIS
                && auto.getBeforeStart().contains(secondsLeft);
    }

    /**
     * @param time the time left before the start, or {@code null} without a countdown, which drops the lines using it
     */
    static Component joinMessage(
            MainConfig.ProxyAnnounce config, String prefix, String host, String server, @Nullable String time) {
        UnaryOperator<String> fill = text -> text.replace("<prefix>", prefix)
                .replace("<host>", host)
                .replace("<server>", server);

        return Component.join(
                        JoinConfiguration.newlines(),
                        config.getMessage().stream()
                                .filter(line -> time != null || !line.contains("<time>"))
                                .map(line -> time != null ? line.replace("<time>", time) : line)
                                .map(fill)
                                .map(TextUtil::colorize)
                                .toList())
                .clickEvent(ClickEvent.runCommand(fill.apply(config.getCommand())))
                .hoverEvent(HoverEvent.showText(TextUtil.colorize(fill.apply(config.getHover()))));
    }

    static byte[] broadcastPayload(Component message) {
        ByteArrayDataOutput out = ByteStreams.newDataOutput();
        out.writeUTF("MessageRaw");
        out.writeUTF("ALL");
        out.writeUTF(GsonComponentSerializer.gson().serialize(message));
        return out.toByteArray();
    }
}
