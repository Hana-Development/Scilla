package org.hanayori.scilla.game;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.command.CommandSender;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.Utilities;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
public class GameSetting {

    @Inject
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private transient GameService gameService;

    @Inject
    @Getter(AccessLevel.NONE)
    @Setter(AccessLevel.NONE)
    private transient TeamService teamService;

    private UUID configId;

    private String configName;
    private String savedBy;
    private String savedDate;

    private int teamSize;
    private int finalHeal;
    private int gracePeriod;
    private int borderSize;
    private int firstShrink;
    private int netherTime;
    private int appleRate;

    private boolean lastBorderFlat;
    private boolean shears;
    private boolean lateScatter;
    private boolean godApple;
    private boolean pearlDamage;
    private boolean chatBeforePvp;
    private boolean nether;
    private boolean bedBomb;

    private boolean speed1;
    private boolean speed2;
    private boolean strength1;
    private boolean strength2;
    private boolean poison;
    private boolean invisible;

    private List<String> enabledScenarios;

    private boolean def;
    private boolean loaded;

    public GameSetting(UUID configId) {
        this.configId = configId;
    }

    public GameSetting(GameSetting other) {
        this.configId = other.getConfigId();
        this.configName = other.getConfigName();
        this.savedBy = other.getSavedBy();
        this.savedDate = other.getSavedDate();

        this.teamSize = other.getTeamSize();
        this.finalHeal = other.getFinalHeal();
        this.gracePeriod = other.getGracePeriod();
        this.borderSize = other.getBorderSize();
        this.firstShrink = other.getFirstShrink();
        this.netherTime = other.getNetherTime();
        this.appleRate = other.getAppleRate();

        this.lastBorderFlat = other.isLastBorderFlat();
        this.shears = other.isShears();
        this.lateScatter = other.isLateScatter();
        this.godApple = other.isGodApple();
        this.pearlDamage = other.isPearlDamage();
        this.chatBeforePvp = other.isChatBeforePvp();
        this.nether = other.isNether();
        this.bedBomb = other.isBedBomb();

        this.speed1 = other.isSpeed1();
        this.speed2 = other.isSpeed2();
        this.strength1 = other.isStrength1();
        this.strength2 = other.isStrength2();
        this.poison = other.isPoison();
        this.invisible = other.isInvisible();

        this.enabledScenarios = other.getEnabledScenarios() != null ? List.copyOf(other.getEnabledScenarios()) : null;

        this.def = other.isDef();
        this.loaded = other.isLoaded();
    }

    public void setMaxTeamSize(int size) {
        if (size < gameService.getGame().getSetting().getTeamSize()) {
            List<Team> teamsToDisband = new ArrayList<>();
            teamService.getTeams().forEach((id, team) -> {
                if (team.getMembers(false).size() > size) {
                    team.sendMessage(
                            "<red>The max team size has been change to lower than your currently team size so your team has been disbanded.");
                    teamsToDisband.add(team);
                }
            });

            teamsToDisband.forEach(teamService::deleteTeam);
        }

        gameService.getGame().getSetting().setTeamSize(size);
    }

    public void setConfig(ConfigType configType, Object value, @Nullable CommandSender sender) {
        configType.apply(this, value);
        if (sender != null) {
            String message;
            if (value instanceof Boolean b) {
                message = b ? Message.CONFIG_CHANGED_ENABLED : Message.CONFIG_CHANGED_DISABLED;
            } else {
                message = Message.CONFIG_CHANGED.replace("<value>", value.toString());
            }

            Utilities.broadcast(message.replace("<config>", Utilities.getFormattedName(configType.name()))
                    .replace("<player>", sender.getName()));
        }
    }
}
