package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.hanayori.scilla.metadata.MetaKey;
import org.hanayori.scilla.profile.Stats;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.utils.cooldown.CombatCooldown;

@UtilityClass
public class KeyEx {

    // Snapshot
    public MetaKey<Snapshot> SNAPSHOT_KEY = MetaKey.create("scilla:snapshot-key", Snapshot.class);
    // Game Kills
    public MetaKey<Stats> GAME_KILLS_KEY = MetaKey.create("scilla:game-kills-key", Stats.class);
    // Combat
    public MetaKey<CombatCooldown> COMBAT_COOLDOWN_KEY =
            MetaKey.create("scilla:combat-cooldown-key", CombatCooldown.class);
    // Team
    public MetaKey<Team> TEAM_KEY = MetaKey.create("scilla:team-key", Team.class);
}
