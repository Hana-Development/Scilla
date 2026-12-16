package org.hanayori.scilla.manager.border.visual.impl;

import org.hanayori.aster.component.Inject;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.manager.WorldService;
import org.hanayori.scilla.manager.border.visual.BorderProvider;

public class NetherBorderProvider implements BorderProvider {

    @Inject
    private GameService gameService;

    @Inject
    private WorldService worldService;

    @Override
    public int getMinX() {
        return -gameService.getGame().getSetting().getBorderSize()
                / worldService.getNetherScale();
    }

    @Override
    public int getMaxX() {
        return gameService.getGame().getSetting().getBorderSize()
                / worldService.getNetherScale();
    }

    @Override
    public int getMinZ() {
        return -gameService.getGame().getSetting().getBorderSize()
                / worldService.getNetherScale();
    }

    @Override
    public int getMaxZ() {
        return gameService.getGame().getSetting().getBorderSize()
                / worldService.getNetherScale();
    }
}
