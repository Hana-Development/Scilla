package org.hanayori.scilla;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.hanayori.aster.component.Inject;
import org.hanayori.aster.plugin.Plugin;
import org.hanayori.scilla.api.ScillaAPI;
import org.hanayori.scilla.canvas.CanvasEvents;

@Slf4j
public final class Scilla extends Plugin {

    /** Canvas runs every region on its own thread and has its own events and world unloading. */
    public static final boolean CANVAS = isCanvas();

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

    private static boolean isCanvas() {
        try {
            Class.forName("io.canvasmc.canvas.WorldUnloadResult");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    @Override
    public void onPluginEnable() {
        ScillaAPI.setApi(this.api);
        if (CANVAS) {
            getServer().getPluginManager().registerEvents(new CanvasEvents(this), this);
        }
    }

    @Override
    public void onPluginDisable() {
        ScillaAPI.setApi(null);
    }
}
