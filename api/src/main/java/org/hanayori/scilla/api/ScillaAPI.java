package org.hanayori.scilla.api;

public final class ScillaAPI {

    private static IScillaAPI api;

    private ScillaAPI() {
    }

    /**
     * @return the API, or {@code null} if Scilla is not enabled
     */
    public static IScillaAPI getApi() {
        return api;
    }

    /**
     * Internal, called by Scilla on enable/disable. Do not call this from other plugins.
     */
    public static void setApi(IScillaAPI api) {
        ScillaAPI.api = api;
    }
}
