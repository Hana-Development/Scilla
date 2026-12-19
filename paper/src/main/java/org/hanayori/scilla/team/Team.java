package org.hanayori.scilla.team;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.util.HSVLike;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.game.GameState;
import org.hanayori.scilla.profile.Profile;
import org.hanayori.scilla.profile.ProfileService;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.cooldown.CombatCooldown;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import java.util.concurrent.CopyOnWriteArrayList;

public class Team {

    private static final float HUE_OFFSET = ThreadLocalRandom.current().nextFloat();

    @Inject
    private TeamService teamService;

    @Inject
    private ProfileService profileService;

    @Inject
    private GameService gameService;

    @Getter
    private final int id;

    @Getter
    private final String color;

    @Getter
    private Profile leader;

    private final List<UUID> members;

    @Getter
    private final Inventory inventory;

    @Getter @Setter private boolean fill = true;

    @Getter @Setter private volatile int teamKills;

    @Getter @Setter private volatile Location scatterLocation;

    @Getter @Setter private volatile CombatCooldown combatCooldown;

    public Team(int id, Profile leader) {
        this.id = id;
        this.color = generateColor(id);
        this.leader = leader;
        this.members = new CopyOnWriteArrayList<>(List.of(leader.getUniqueId()));
        this.inventory = Bukkit.createInventory(null, 27, Component.text("Team #" + id));
        teamService.getTeams().put(id, this);
    }

    public synchronized void addTeamKill() {
        teamKills++;
    }

    public void setLeader(Player player) {
        this.leader = profileService.getProfile(player.getUniqueId());
    }

    public List<UUID> getMembers(boolean onlyAlive) {
        if (onlyAlive) {
            return this.members.stream().filter(UHCUtils::isAlive).collect(Collectors.toList());
        } else {
            return this.members;
        }
    }

    public void addMember(Player player) {
        this.members.add(player.getUniqueId());
        UHCUtils.setTeam(player, this);

        if (gameService.getRegistry().getState() == GameState.INGAME) {
            setTeamKills(UHCUtils.getGameKills(player));
        }

        sendMessage(Message.TEAM_MEMBER_JOINED.replace("<player>", player.getName()));
    }

    public void removeMember(Player player) {
        sendMessage(Message.TEAM_MEMBER_LEFT.replace("<player>", player.getName()));

        this.members.remove(player.getUniqueId());
        UHCUtils.setTeam(player, null);
    }

    public void sendMessage(String message) {
        for (UUID member : this.members) {
            Player player = Bukkit.getPlayer(member);
            if (player != null) {
                player.sendRichMessage(message);
            }
        }
    }

    public boolean isSame(Team team) {
        return team != null && this.id == team.getId();
    }

    static String generateColor(int id) {
        return generateColor(id, HUE_OFFSET);
    }

    static String generateColor(int id, float hueOffset) {
        // Random base offset per run + golden-angle spacing keeps teams both random and visually distinct.
        float hue = (float) ((hueOffset + Math.abs((long) id) * 0.618033988749895) % 1.0);
        return TextColor.color(HSVLike.hsvLike(hue, 0.72f, 0.95f)).asHexString();
    }
}
