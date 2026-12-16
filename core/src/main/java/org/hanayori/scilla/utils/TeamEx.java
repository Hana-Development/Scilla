package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.inventory.Inventory;
import org.hanayori.scilla.metadata.MetaKey;

@UtilityClass
public class TeamEx {

    public MetaKey<Boolean> TEAM_FILL = MetaKey.create("scilla:team-fill", Boolean.class);
    public MetaKey<Integer> TEAM_KILLS = MetaKey.create("scilla:team-kills", Integer.class);
    public MetaKey<Location> SCATTER_LOCATION = MetaKey.create("scilla:scatter-location", Location.class);
    public MetaKey<Inventory> TEAM_INVENTORY = MetaKey.create("scilla:team-inventory", Inventory.class);
    public MetaKey<Boolean> TEAM_CHAT = MetaKey.create("scilla:team-chat", Boolean.class);
}
