package org.hanayori.scilla.provider;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.hanayori.aster.component.DependsOn;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.nametag.BelowName;
import org.hanayori.aster.nametag.NameTag;
import org.hanayori.aster.nametag.NameTagAdapter;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.scenario.ScenarioService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.config.ConfigService;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.hook.PluginHookService;
import org.hanayori.scilla.utils.UHCUtils;
import org.jetbrains.annotations.Nullable;

@DependsOn(ConfigService.class)
@Service
public class NameTagProvider extends NameTagAdapter {

    private final GameService gameService;
    private final PluginHookService pluginHookService;
    private final ScenarioService scenarioService;
    private final MainConfig mainConfig;

    private String teamPrefix;
    private NamedTextColor spectatorColor;
    private NamedTextColor noCleanColor;
    private NamedTextColor doNotDisturbColor;
    private NamedTextColor friendlyColor;
    private NamedTextColor enemyColor;

    public NameTagProvider(
            GameService gameService,
            PluginHookService pluginHookService,
            ScenarioService scenarioService,
            MainConfig mainConfig) {
        super("scilla-nametag", 100);
        this.gameService = gameService;
        this.pluginHookService = pluginHookService;
        this.scenarioService = scenarioService;
        this.mainConfig = mainConfig;
    }

    @PostInit
    public void onPostInit() {
        MainConfig.NameTag nameTag = mainConfig.getNameTag();
        this.teamPrefix = nameTag.getTeamPrefix();
        this.spectatorColor = nameTag.getSpectator();
        this.noCleanColor = nameTag.getNoClean();
        this.doNotDisturbColor = nameTag.getDoNotDisturb();
        this.friendlyColor = nameTag.getFriendly();
        this.enemyColor = nameTag.getEnemy();
    }

    @Override
    public @Nullable NameTag fetch(Player viewer, Player target) {
        if (viewer == null || target == null || !mainConfig.getNameTag().isEnabled()) {
            return null;
        }

        boolean redVsBlue = scenarioService.isEnabled("Red vs Blue");
        Team targetTeam = UHCUtils.getTeam(target);

        NamedTextColor color = determineColor(viewer, target, targetTeam, redVsBlue);
        String prefix = "";

        boolean isTeamGame = gameService.getGame().getSetting().getTeamSize() > 1;
        if (isTeamGame && targetTeam != null && !redVsBlue) {
            prefix = teamPrefix.replace("<team>", String.valueOf(targetTeam.getId())) + " ";
        }

        return NameTag.builder().color(color).prefix(prefix).build();
    }

    @Override
    public @Nullable BelowName fetchBelowName(Player viewer, Player target) {
        if (!mainConfig.isHealthBelowName() || scenarioService.isEnabled("Secret Health")) {
            return null;
        }
        return BelowName.of(Criteria.HEALTH, "<red>❤");
    }

    private NamedTextColor determineColor(Player player, Player target, Team targetTeam, boolean redVsBlue) {
        if (gameService.getRegistry().getState() != GameState.INGAME) {
            return NamedTextColor.WHITE;
        }

        if (!UHCUtils.isAlive(target.getUniqueId())) {
            return spectatorColor;
        }

        if (UHCUtils.hasNoClean(target)) {
            return noCleanColor;
        }

        if (redVsBlue) {
            return targetTeam != null && targetTeam.getId() == 0 ? NamedTextColor.RED : NamedTextColor.BLUE;
        }

        Team profileTeam = UHCUtils.getTeam(player);
        if (scenarioService.isEnabled("Do Not Disturb") && targetTeam != null) {
            boolean targetInCombat = UHCUtils.isInCombat(targetTeam);
            if (targetInCombat
                    && (!UHCUtils.isInCombat(profileTeam) || UHCUtils.isCombatWith(targetTeam, profileTeam))) {
                return doNotDisturbColor;
            }
        }

        return targetTeam != null && targetTeam.isSame(profileTeam) ? friendlyColor : enemyColor;
    }
}
