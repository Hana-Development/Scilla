package org.hanayori.scilla.utils.cooldown;

import org.hanayori.scilla.game.registry.CombatLogger;
import org.hanayori.scilla.utils.TimeFormatUtils;

import java.util.function.Consumer;

public class CombatLoggerCooldown extends Cooldown<CombatLogger> {

    public CombatLoggerCooldown(long defaultCooldown, Consumer<CombatLogger> removalListener) {
        super(defaultCooldown, removalListener);
    }

    public String getCooldownTimer(CombatLogger combatLogger) {
        return TimeFormatUtils.formatMillis(this.getCooldown(combatLogger));
    }
}
