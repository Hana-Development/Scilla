package org.hanayori.scilla.provider;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.nametag.BelowName;
import org.hanayori.aster.nametag.NameTag;
import org.hanayori.aster.nametag.NameTagAdapter;
import org.hanayori.aster.util.text.TextUtil;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.utils.UHCUtils;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NameTagProvider extends NameTagAdapter {

    private static final Map<String, NamedTextColor> RANK_COLORS = new ConcurrentHashMap<>();

    private final GameService gameService;
    private final PluginHookService pluginHookService;
    private final ScenarioService scenarioService;

    public NameTagProvider(
            GameService gameService,
            PluginHookService pluginHookService,
            ScenarioService scenarioService) {
        super("scilla-nametag", 100);
        this.gameService = gameService;
        this.pluginHookService = pluginHookService;
        this.scenarioService = scenarioService;
    }

    @Override
    public @Nullable NameTag fetch(Player viewer, Player target) {
        if (viewer == null || target == null) {
            return null;
        }

        if (!UHCUtils.isAlive(target.getUniqueId())) {
            return NameTag.builder().color(NamedTextColor.GRAY).prefix("<gray>[Spec] ").build();
        }

        String rankPrefix = pluginHookService.getRankHook().getRankPrefix(target.getUniqueId());
        String key = rankPrefix == null ? "" : rankPrefix;
        NamedTextColor color = RANK_COLORS.computeIfAbsent(key, NameTagProvider::extractRankColor);

        if (gameService.getRegistry().getState() != GameState.INGAME) {
            return NameTag.builder().color(color).prefix(formatLobbyPrefix(key)).build();
        }

        boolean redVsBlue = scenarioService.isEnabled("Red vs Blue");
        Team targetTeam = UHCUtils.getTeam(target);
        String prefix = "";

        boolean isTeamGame = gameService.getGame().getSetting().getTeamSize() > 1;
        if (isTeamGame && targetTeam != null && !redVsBlue) {
            prefix = "<" + targetTeam.getColor() + ">[" + targetTeam.getId() + "] ";
        }

        String suffix = " <#383838>[<red>" + UHCUtils.getGameKills(target) + "<#383838>]";

        return NameTag.builder().color(color).prefix(prefix).suffix(suffix).build();
    }

    @Override
    public @Nullable BelowName fetchBelowName(Player viewer, Player target) {
        if (scenarioService.isEnabled("Secret Health")) {
            return null;
        }
        return BelowName.of(Criteria.HEALTH, "<red>❤");
    }

    static String formatLobbyPrefix(@Nullable String rankPrefix) {
        if (rankPrefix == null || rankPrefix.isEmpty()) {
            return "";
        }
        String mini = rankPrefix.indexOf('§') >= 0
                ? TextUtil.toMiniMessage(LegacyComponentSerializer.legacySection().deserialize(rankPrefix))
                : (rankPrefix.indexOf('&') >= 0 && rankPrefix.indexOf('<') < 0)
                        ? TextUtil.toMiniMessage(LegacyComponentSerializer.legacyAmpersand().deserialize(rankPrefix))
                        : rankPrefix;
        return mini.endsWith(" ") ? mini : mini + " ";
    }

    static NamedTextColor extractRankColor(@Nullable String rankPrefix) {
        if (rankPrefix == null || rankPrefix.isBlank()) {
            return NamedTextColor.WHITE;
        }
        // Append a probe char so a trailing color tag (e.g. "<#BFE8FF>" or "&b") isn't dropped by the parser.
        String probed = rankPrefix + "a";
        Component component;
        if (probed.indexOf('§') >= 0) {
            component = LegacyComponentSerializer.legacySection().deserialize(probed);
        } else if (probed.indexOf('&') >= 0 && probed.indexOf('<') < 0) {
            component = LegacyComponentSerializer.legacyAmpersand().deserialize(probed);
        } else {
            component = TextUtil.colorize(probed);
        }
        TextColor last = lastColor(component, null);
        return last != null ? NamedTextColor.nearestTo(last) : NamedTextColor.WHITE;
    }

    private static @Nullable TextColor lastColor(Component component, @Nullable TextColor inherited) {
        TextColor effective = component.color() != null ? component.color() : inherited;
        TextColor last = component instanceof TextComponent text && !text.content().isEmpty() ? effective : null;
        for (Component child : component.children()) {
            TextColor childLast = lastColor(child, effective);
            if (childLast != null) {
                last = childLast;
            }
        }
        return last;
    }
}
