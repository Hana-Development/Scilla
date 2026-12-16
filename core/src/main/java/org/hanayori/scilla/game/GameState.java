package org.hanayori.scilla.game;

/**
 * Lifecycle state of a Scilla UHC game.
 */
public enum GameState {
    /**
     * Players are waiting in the lobby before the game starts.
     */
    LOBBY,
    /**
     * Players are being scattered across the UHC world.
     */
    SCATTERING,
    /**
     * The UHC game is actively running.
     */
    INGAME,
    /**
     * The game has ended and cleanup/reboot is in progress.
     */
    ENDING
}
