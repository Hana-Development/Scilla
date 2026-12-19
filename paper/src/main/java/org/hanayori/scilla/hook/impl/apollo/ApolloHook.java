package org.hanayori.scilla.hook.impl.apollo;

import com.lunarclient.apollo.Apollo;
import com.lunarclient.apollo.common.location.ApolloLocation;
import com.lunarclient.apollo.module.team.TeamMember;
import com.lunarclient.apollo.module.team.TeamModule;
import lombok.extern.slf4j.Slf4j;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.hook.PluginHook;

import java.awt.Color;
import java.util.List;
import java.util.Objects;

@Slf4j
public class ApolloHook implements PluginHook {

    private TeamModule teamModule;

    @Override
    public void register() {
        this.teamModule = Apollo.getModuleManager().getModule(TeamModule.class);

        log.info("Hooked 'Apollo' for LunarClient support.");
    }

    public void refreshTeam(Team team) {
        List<TeamMember> teammates = team.getMembers(true).stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .map(this::createTeamMember)
                .toList();

        team.getMembers(true)
                .forEach(uuid -> Apollo.getPlayerManager()
                        .getPlayer(uuid)
                        .ifPresent(apolloPlayer -> teamModule.updateTeamMembers(apolloPlayer, teammates)));
    }

    private TeamMember createTeamMember(Player member) {
        Location location = member.getLocation();
        World world = location.getWorld();
        if (world == null) {
            return TeamMember.builder().build();
        }

        return TeamMember.builder()
                .playerUuid(member.getUniqueId())
                .displayName(Component.text(member.getName(), NamedTextColor.WHITE))
                .markerColor(Color.GREEN)
                .location(ApolloLocation.builder()
                        .world(world.getName())
                        .x(location.getX())
                        .y(location.getY())
                        .z(location.getZ())
                        .build())
                .build();
    }
}
