package org.hanayori.scilla.manager.border.visual.impl;

import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.manager.border.visual.BorderProvider;

public class OverworldBorderProvider implements BorderProvider {

    @Override
    public int getMinX() {
        return -Scilla.getService(GameService.class).getGame().getSetting().getBorderSize();
    }

    @Override
    public int getMaxX() {
        return Scilla.getService(GameService.class).getGame().getSetting().getBorderSize();
    }

    @Override
    public int getMinZ() {
        return -Scilla.getService(GameService.class).getGame().getSetting().getBorderSize();
    }

    @Override
    public int getMaxZ() {
        return Scilla.getService(GameService.class).getGame().getSetting().getBorderSize();
    }
}
