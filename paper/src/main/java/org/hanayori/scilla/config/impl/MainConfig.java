package org.hanayori.scilla.config.impl;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.Comment;
import org.hanayori.aster.config.ConfigFile;
import org.hanayori.scilla.kit.Kit;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@Service
public final class MainConfig extends ConfigFile {

    @Comment("The location where players will spawn while waiting for the game to start.")
    private Location lobbyLocation = new Location(Bukkit.getWorlds().getFirst(), 0, 100, 0);

    @Comment("The time in minutes before scattering begins when the whitelist will automatically be disabled.")
    private int whitelistOffBefore = 10;

    @Comment("The time in minutes to remove a disconnected player from the game after they log out.")
    private int logoutTimer = 10;

    @Comment("If true, the chat will be cleared when the game starts.")
    private boolean clearChatOnStart = true;

    @Comment("The timezone of your server, used for handling time-based systems.")
    private String timeZone = "Asia/Bangkok";

    @Comment("Choose the size for pre generate the world 500 means 500x500 from the center x:0, z:0 (Use -1 for using current border size).")
    private int preGenerateWorldSize = 500;

    @Comment("The countdown after scattering finishes. This is recommended at 20 seconds to let the server's TPS stabilize.")
    private int stabilizeSeconds = 20;

    @Comment({
        "Defines the scale for nether compare to the overworld.",
        "Normally 8 blocks in nether is equals 1 blocks in overworld (8:1).",
        "NOTE: It is recommended to set it to 2 for UHC gameplay (2:1)."
    })
    private int netherScale = 2;

    @Comment("When enabled a lightning strike will happen on the place of the player death.")
    private boolean strikeLightningOnDeath = true;

    @Comment("Settings related to game worlds.")
    private World world = new World();

    @Comment("Customize the kit player players.")
    private KitConfig kit = new KitConfig();

    @Comment("Customize the autostart system to match your server.")
    private AutoStart autoStart = new AutoStart();

    @Comment("Settings for announcing the game to every server on the proxy (BungeeCord/Velocity).")
    private ProxyAnnounce announce = new ProxyAnnounce();

    @Comment("Settings for the world border.")
    private Border border = new Border();

    @Comment("Manage whitelisted players or the whitelist status.")
    private WhiteList whiteList = new WhiteList();

    @Comment("Settings related to chat format features.")
    private ChatFormat chatFormat = new ChatFormat();

    @Comment("Settings related to chat prefix features.")
    private ChatPrefix chatPrefix = new ChatPrefix();

    public MainConfig() {
        super("config");
    }

    @Getter
    public static class AutoStart {

        @Comment("If true, the AutoStart feature will be enabled.")
        private boolean enabled = false;

        @Comment("The minimum number of players required before the start countdown begins.")
        private int minPlayers = 20;

        @Comment("Countdown time (in seconds) before the game starts once the minimum player count is reached.")
        private int timer = 180;

        @Comment("If true, the countdown will be canceled if the player count drops below the minimum required.")
        private boolean canceled = true;

        @Comment("The section for announcement message.")
        private Announce announce = new Announce();

        @Getter
        public static class Announce {

            @Comment("If true, a message will be sent showing how many more players are needed for AutoStart.")
            private boolean enabled = true;

            @Comment("The interval (in seconds) between announcement messages.")
            private int interval = 30;

            @Comment("The announcement message that will be sent.")
            private String message = "<prefix> <red><required> more players are required to start!";
        }
    }

    @Getter
    public static class ProxyAnnounce {

        @Comment({
            "The lines of the announcement. Clicking any of them runs the command below.",
            "Placeholders for message, command and hover: <prefix>, <host>, <server> (this server's name on the proxy).",
            "The message also has <time> (time left before the start, as MM:SS). Lines using it are hidden without a countdown."
        })
        private List<String> message = List.of(
                "",
                "<prefix> <white>A UHC game is open on <#74D2ED><server><white>!",
                "<white>Starting in <#74D2ED><time><white>.",
                "<green><b>[Click to join]",
                "");

        @Comment("The command a player runs by clicking the announcement.")
        private String command = "/server <server>";

        @Comment("The text shown when hovering over the announcement.")
        private String hover = "<green>Click to join the UHC server!";

        @Comment("Announce automatically during the start countdown.")
        private Auto auto = new Auto();

        @Getter
        public static class Auto {

            @Comment("If true, the game will be announced automatically.")
            private boolean enabled = false;

            @Comment({
                "How many seconds before the start to announce, e.g. 60 announces 1 minute before. Add more for repeats.",
                "Skipped while the whitelist is on, or if the game was already announced less than 25 seconds ago."
            })
            private List<Integer> beforeStart = List.of(300, 240, 180, 120, 60, 30);
        }
    }

    @Getter
    @Setter
    public static class KitConfig {

        @Comment("If true, the kit system will be enable.")
        private boolean enabled = false;

        @Comment("The default kit that will given to player when random kit is disabled.")
        private int defaultKit = 0;

        @Comment("Make each player get randomly kit.")
        private boolean randomKit = false;

        @Comment("Available kits.")
        private Map<Integer, Kit> kits = Map.of(
                0,
                new Kit(
                        new ItemStack[4],
                        Arrays.copyOf(new ItemStack[] {new ItemStack(Material.COOKED_BEEF, 10)}, 36)));
    }

    @Getter
    @Setter
    public static class World {

        @Comment("The name of the main game world.")
        private String game = "uhc_game";

        @Comment("The name of the nether world.")
        private String nether = "uhc_nether";

        @Comment("Do not touch unless you know what this does.")
        private boolean loaded = false;

        @Comment("Do not touch unless you know what this does.")
        private boolean played = true;
    }

    @Getter
    @Setter
    public static class Border {

        @Comment("The time in minutes between each border shrink.")
        private int interval = 5;

        @Comment("A list of allowed border sizes that can be set and shrunk to.")
        private List<Integer> allowedSize = List.of(25, 50, 100, 500, 1000, 2000, 3000);

        @Comment("The border size at which random teleportation should begin (Use -1 to disabled).")
        private int randomTeleport = 500;

        private BedrockBorder bedrockBorder = new BedrockBorder();
        private GlassBorder glassBorder = new GlassBorder();
        private VisualBorder visualBorder = new VisualBorder();

        @Getter
        @Setter
        public static class BedrockBorder {

            @Comment("If true, the physical bedrock/wall border will be built on start and shrink.")
            private boolean enabled = true;

            @Comment("The block material to use for the border wall.")
            private Material block = Material.BEDROCK;

            @Comment("The height of the border wall.")
            private int height = 8;
        }

        @Getter
        @Setter
        public static class GlassBorder {

            @Comment("If true, the packet-based glass border will be shown near the border.")
            private boolean enabled = false;

            @Comment("The block material to use for the glass border.")
            private Material block = Material.RED_STAINED_GLASS;
        }

        @Getter
        @Setter
        public static class VisualBorder {

            @Comment("If true, the vanilla Minecraft WorldBorder will be applied.")
            private boolean enabled = true;

            @Comment("Damage per block per second outside the visual border.")
            private double damage = 0.2;

            @Comment("Safe distance in blocks outside the visual border before taking damage.")
            private double damageBuffer = 5.0;
        }
    }

    @Getter
    public static class WhiteList {

        @Comment("If true, the whitelist will be enabled when the server starts.")
        private boolean enabledWhitelist = true;

        @Comment("A list of players who are pre-whitelisted.")
        private List<String> players = List.of("Lotiny", "MizukiRinka");
    }

    @Getter
    public static class ChatFormat {

        @Comment("If true, the default chat format will be overridden by these formats.")
        private boolean enabled = true;

        @Comment("The chat format for normal gameplay.")
        private String normal = "<prefix><player><suffix><gray>: <white><message>";

        @Comment("The chat format for team messages.")
        private String team = "<gray>[<green>Team-Chat<gray>] <reset><prefix><player><suffix><gray>: <white><message>";

        @Comment("The chat format for spectators.")
        private String spectator = "<gray>[Spectate<gray>] <reset><prefix><player><suffix><gray>: <white><message>";
    }

    @Getter
    public static class ChatPrefix {

        @Comment("The prefix for host players.")
        private String hostPrefix = "<gray>[<gold>Host<gray>] <reset>";

        @Comment("The prefix for moderator players.")
        private String modPrefix = "<gray>[<dark_purple>Mod<gray>] <reset>";

        @Comment("The team prefix to use in team games.")
        private String teamPrefix = "<gray>[<green>#<id><gray>] <reset>";
    }
}
