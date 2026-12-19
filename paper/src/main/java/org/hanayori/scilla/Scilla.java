package org.hanayori.scilla;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.plugin.Plugin;
import org.hanayori.scilla.api.ScillaAPI;
import org.hanayori.scilla.canvas.CanvasEvents;
import org.hanayori.scilla.utils.Tasks;

@Slf4j
public final class Scilla extends Plugin {

    @Getter
    private static Scilla instance;

    @Inject
    private ScillaAPIImpl api;

    @Override
    public void onInitial() {
        instance = this;
    }

    @Override
    public void onPreEnable() {
        instance = this;
        try {
            Class.forName("io.papermc.paper.datacomponent.DataComponentTypes");
        } catch (ClassNotFoundException e) {
            log.error("Scilla requires Paper 1.21.11 or newer. Disabling plugin.");
            close();
        }
    }

    @Override
    public void onPluginEnable() {
        ScillaAPI.setApi(this.api);
        if (Tasks.CANVAS) {
            getServer().getPluginManager().registerEvents(new CanvasEvents(this), this);
        }
    }

    @Override
    public void onPluginDisable() {
        ScillaAPI.setApi(null);
    }
}
