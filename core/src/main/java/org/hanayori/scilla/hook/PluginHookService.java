package org.hanayori.scilla.hook;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.hanayori.aster.component.PostInit;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.game.GameService;
import org.hanayori.scilla.team.TeamService;
import org.hanayori.scilla.hook.impl.apollo.ApolloHook;
import org.hanayori.scilla.hook.impl.chunky.ChunkyHook;
import org.hanayori.scilla.hook.impl.placeholderapi.PlaceholderAPIHook;
import org.hanayori.scilla.hook.impl.placeholderapi.PlaceholderAPISupport;
import org.hanayori.scilla.hook.impl.rank.LuckPermsHook;
import org.hanayori.scilla.hook.impl.rank.RankHook;
import org.hanayori.scilla.hook.impl.svc.SVCHook;
import org.hanayori.scilla.manager.WorldService;

@Getter
@Service
public class PluginHookService {

    private ApolloHook apolloHook;
    private PlaceholderAPISupport placeholderApi;
    private ChunkyHook chunkyHook;
    private SVCHook svcHook;
    private RankHook rankHook = RankHook.EMPTY;

    @PostInit
    public void onPostInit() {
        GameService gameService = Scilla.getService(GameService.class);
        WorldService worldService = Scilla.getService(WorldService.class);
        TeamService teamService = Scilla.getService(TeamService.class);

        if (this.hasPlugin("LuckPerms")) {
            LuckPermsHook hook = new LuckPermsHook();
            hook.register();
            rankHook = hook;
        }

        if (this.hasPlugin("Apollo-Bukkit")) {
            ApolloHook hook = new ApolloHook();
            hook.register();
            apolloHook = hook;
        }

        if (this.hasPlugin("PlaceholderAPI")) {
            PlaceholderAPIHook hook = new PlaceholderAPIHook();
            hook.register();
            placeholderApi = hook;
        }

        if (this.hasPlugin("voicechat")) {
            SVCHook hook = new SVCHook(gameService, teamService);
            hook.register();
            svcHook = hook;
        }

        chunkyHook = new ChunkyHook(gameService, worldService);
        chunkyHook.register();
    }

    public String replace(Player player, String message) {
        String replaced = placeholderApi == null ? message : placeholderApi.replace(player, message);
        return replaced;
    }

    private boolean hasPlugin(String plugin) {
        return Bukkit.getPluginManager().getPlugin(plugin) != null
                && Bukkit.getPluginManager().isPluginEnabled(plugin);
    }
}
