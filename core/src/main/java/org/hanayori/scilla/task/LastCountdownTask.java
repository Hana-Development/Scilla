package org.hanayori.scilla.task;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.team.Team;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.utils.Message;
import org.hanayori.scilla.utils.PlayerUtils;
import org.hanayori.scilla.utils.TeamEx;
import org.hanayori.scilla.utils.TimeFormatUtils;
import org.hanayori.scilla.utils.UHCUtils;
import org.hanayori.scilla.utils.Utilities;

public class LastCountdownTask extends AbstractScheduleTask {

    @Inject
    private MainConfig mainConfig;

    @Inject
    private GameService gameService;

    @Override
    public Runnable tick() {
        return () -> {
            decrementSeconds();

            Bukkit.getOnlinePlayers().forEach(player -> {
                Team team = UHCUtils.getTeam(player);
                Location location = player.getLocation();
                Location scatterLocation = team.getStorage().getOrThrow(TeamEx.SCATTER_LOCATION);

                double dx = Math.abs(location.getX() - scatterLocation.getX());
                double dz = Math.abs(location.getZ() - scatterLocation.getZ());

                if (dx > 5 || dz > 5) {
                    player.teleport(scatterLocation);
                }
            });

            if (getSeconds() == 0) {
                cancel();
                return;
            }

            if (isImportanceSeconds(getSeconds())) {
                PlayerUtils.playSound(Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
                Utilities.broadcast(Message.START_TIME.replace("<time>", TimeFormatUtils.formatTimeUnit(getSeconds())));
            }
        };
    }

    @Override
    public void onStart() {
        setSeconds(mainConfig.getStabilizeSeconds());
    }

    @Override
    public void onCancel() {
        gameService.getGame().start();
    }
}
