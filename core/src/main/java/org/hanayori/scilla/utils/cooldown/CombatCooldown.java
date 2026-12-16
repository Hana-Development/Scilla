package org.hanayori.scilla.utils.cooldown;

import lombok.Getter;
import org.hanayori.scilla.team.Team;

@Getter
public class CombatCooldown extends Cooldown<Team> {

    private final Team team;

    public CombatCooldown(long defaultCooldown, Team team) {
        super(defaultCooldown);
        this.team = team;
    }
}
