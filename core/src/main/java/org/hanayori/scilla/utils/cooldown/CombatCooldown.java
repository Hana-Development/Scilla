package org.hanayori.scilla.utils.cooldown;

import lombok.Getter;
import org.hanayori.scilla.team.Team;

import java.text.DecimalFormat;

@Getter
public class CombatCooldown extends Cooldown<Team> {

    private final DecimalFormat secondFormat;
    private final Team team;

    public CombatCooldown(long defaultCooldown, Team team) {
        super(defaultCooldown);
        this.secondFormat = new DecimalFormat("#0.0");
        this.team = team;
    }

    public String getCooldownMillis(Team team) {
        return secondFormat.format((float) this.getCooldown(team) / 1000.0F);
    }
}
