package org.hanayori.scilla.config.impl;

import lombok.Getter;
import org.hanayori.aster.component.Service;
import org.hanayori.aster.config.ConfigFile;

@Getter
@Service
public final class MessageConfig extends ConfigFile {

    public MessageConfig() {
        super("message");
    }

    private String prefix = "<#74D2ED><b>UHC</b> <white>»";

    private General general = new General();
    private Announce announce = new Announce();
    private Login login = new Login();
    private Config config = new Config();
    private Schedule schedule = new Schedule();
    private Host host = new Host();
    private Game game = new Game();
    private Death death = new Death();
    private LateScatter lateScatter = new LateScatter();
    private ReScatter reScatter = new ReScatter();
    private Respawn respawn = new Respawn();
    private Whitelist whitelist = new Whitelist();
    private Border border = new Border();
    private Team team = new Team();
    private Practice practice = new Practice();
    private Hologram hologram = new Hologram();
    private Chat chat = new Chat();
    private Data data = new Data();
    private Scenario scenario = new Scenario();

    @Getter
    public static class General {

        private String setSpawn = "<prefix> <white>You’ve set this location as the <#74D2ED>Lobby Location<white>.";
        private String clearLag = "<prefix> <green>Successfully removed all entities in the <world> world.";
        private String wrongState = "<prefix> <red>You can’t do that in this state.";
        private String health = "<prefix> <#74D2ED><target><green>’s health: <red><health><dark_red>❤";
        private String invseeSpectatorOnly = "<red>You must be in spectator mode to use this command.";
        private String leaderboardLoadFailed = "<red>Failed to load leaderboards. Please try again later.";
    }

    @Getter
    public static class Announce {

        private String cooldown = "<prefix> <red>Please wait <seconds>s before announcing again.";
        private String noProxy = "<prefix> <red>The proxy didn’t respond. Is BungeeCord plugin messaging enabled on it?";
    }

    @Getter
    public static class Login {

        private String disallowWhitelist = "<red>The server is currently whitelisted.";
        private String disallowScatter = "<red>Scatter is currently happening. Try again later!";
        private String disallowEnd = "<red>The game has already ended.";
    }

    @Getter
    public static class Config {

        private String changed = "<prefix> <#74D2ED><config><white> has been set to <#74D2ED><value><white> by <#74D2ED><player>";
        private String changedEnabled = "<prefix> <#74D2ED><config><white> has been <green>enabled <white>by <#74D2ED><player>";
        private String changedDisabled = "<prefix> <#74D2ED><config><white> has been <red>disabled <white>by <#74D2ED><player>";
        private String editName = "<prefix> <green>Changed this config name to <reset><name>";
    }

    @Getter
    public static class Schedule {

        private String noSchedule = "<prefix> <red>The countdown hasn’t been set yet. Use '/uhc schedule <time>' to set it.";
        private String cancel = "<prefix> <red>You’ve canceled the countdown.";
        private String alreadySet = "<prefix> <red>The countdown is already running. Type '/uhc schedule cancel' to stop it.";
        private String set = "<prefix> <white>You’ve set the countdown to <#74D2ED><time><white>.";
        private String minimum = "<prefix> <red>The start time must be greater than 10 seconds.";
        private String cancelled = "<red>The countdown time has been cancelled.";
    }

    @Getter
    public static class Host {

        private String alreadyHaveHost = "<prefix> <white>The host for this game is already set to <#74D2ED><host><white>.";
        private String setHost = "<prefix> <white>You’ve set <#74D2ED><target> <white>as the host.";
        private String removeHost = "<prefix> <red>You’ve removed <bold><target></bold> from being the host.";
    }

    @Getter
    public static class Game {

        private String gracePeriodTime = "<prefix> <white>Grace Period end in <#74D2ED><time><white>.";
        private String finalHealTime = "<prefix> <white>Final Heal in <#74D2ED><time><white>.";
        private String rebootTime = "<prefix> <red>The server will shutdown in <dark_red><bold><time></bold><red>.";
        private String scatterTime = "<prefix> <white>Scattering starts in <#74D2ED><time><white>.";
        private String scatterFinished = "<prefix> <green>Finished scatter all players!";
        private String startTime = "<prefix> <white>The game starts in <#74D2ED><time><white>.";
        private String started = "<prefix> <white>The game has started. Good Luck!";
        private String win = "<green>Congratulations to <#74D2ED><winners><green> for winning this UHC game!";
        private String finalHeal = "<#74D2ED>All players have been healed.";
        private String pvpEnabled = "<#74D2ED>PvP is now enabled.";
        private String chatUnmuted = "<green>The chat is now un-muted!";
        private String endKick = "<red>The game has been ended!";
        private String potionNotAllowed = "<red>This potion is not allowed!";
        private String ipvpFireBlocked = "<red>You are not allowed to place or fire in grace period to prevent iPvP.";
        private String ipvpLavaBlocked = "<red>You are not allowed to place lava or fire in grace period to prevent iPvP.";
        private String endDisabled = "<prefix> <red>The End is currently disabled.";
        private String netherDisabled = "<prefix> <red>Nether is currently disabled!";
        private String netherTimeLocked = "<red>You can't access the nether before <time> minute(s).";
        private String netherBorderLocked = "<red>You can't access the nether after the border shrinks to 500x500.";
        private String pearlOutsideBorder = "<red>You can't pearl outside the border.";
        private String spectatorNetherBlocked = "<red>You can't access the nether as a spectator.";
        private String spectatorBoundLimit = "<red>You may only spectate within a 100x100 blocks area!";
        private String bedBombDisabled = "<prefix> <red>Bed Bomb is currently disabled.";
    }

    @Getter
    public static class Death {

        private String playerKill = "<prefix> <white><head:<player>><red><player>[<player_kills>] was slain by <white><head:<killer>><red><killer>[<killer_kills>].";
        private String playerKillProjectile = "<prefix> <white><head:<player>><red><player>[<player_kills>] was shot by <white><head:<killer>><red><killer>[<killer_kills>] (<distance>m).";
        private String playerKillFall = "<prefix> <white><head:<player>><red><player>[<player_kills>] was knocked off a cliff by <white><head:<killer>><red><killer>[<killer_kills>].";
        private String playerKillExplosion = "<prefix> <white><head:<player>><red><player>[<player_kills>] was blown up by <white><head:<killer>><red><killer>[<killer_kills>].";
        private String playerKillMagic = "<prefix> <white><head:<player>><red><player>[<player_kills>] was killed by <white><head:<killer>><red><killer>[<killer_kills>] using magic.";
        private String playerKillVoid = "<prefix> <white><head:<player>><red><player>[<player_kills>] didn't want to live in the same world as <white><head:<killer>><red><killer>[<killer_kills>].";
        private String playerKillLava = "<prefix> <white><head:<player>><red><player>[<player_kills>] tried to swim in lava to escape <white><head:<killer>><red><killer>[<killer_kills>].";
        private String playerKillFire = "<prefix> <white><head:<player>><red><player>[<player_kills>] was burnt to a crisp whilst fighting <white><head:<killer>><red><killer>[<killer_kills>].";
        private String playerKillDrown = "<prefix> <white><head:<player>><red><player>[<player_kills>] drowned whilst trying to escape <white><head:<killer>><red><killer>[<killer_kills>].";

        private String mobKill = "<prefix> <white><head:<player>><red><player>[<player_kills>] was slain by <entity>.";
        private String mobKillProjectile = "<prefix> <white><head:<player>><red><player>[<player_kills>] was shot by <entity>.";
        private String mobKillExplosion = "<prefix> <white><head:<player>><red><player>[<player_kills>] was blown up by <entity>.";

        private String fall = "<prefix> <white><head:<player>><red><player>[<player_kills>] fell from a high place.";
        private String fire = "<prefix> <white><head:<player>><red><player>[<player_kills>] burned to death.";
        private String lava = "<prefix> <white><head:<player>><red><player>[<player_kills>] tried to swim in lava.";
        private String drown = "<prefix> <white><head:<player>><red><player>[<player_kills>] drowned.";
        private String suffocation = "<prefix> <white><head:<player>><red><player>[<player_kills>] suffocated in a wall.";
        private String voidDeath = "<prefix> <white><head:<player>><red><player>[<player_kills>] fell out of the world.";
        private String explosion = "<prefix> <white><head:<player>><red><player>[<player_kills>] blew up.";
        private String cactus = "<prefix> <white><head:<player>><red><player>[<player_kills>] was pricked to death.";
        private String starvation = "<prefix> <white><head:<player>><red><player>[<player_kills>] starved to death.";
        private String magic = "<prefix> <white><head:<player>><red><player>[<player_kills>] was killed by magic.";
        private String wither = "<prefix> <white><head:<player>><red><player>[<player_kills>] withered away.";
        private String lightning = "<prefix> <white><head:<player>><red><player>[<player_kills>] was struck by lightning.";
        private String fallingBlock = "<prefix> <white><head:<player>><red><player>[<player_kills>] was squashed by a falling block.";
        private String flyIntoWall = "<prefix> <white><head:<player>><red><player>[<player_kills>] experienced kinetic energy.";
        private String freeze = "<prefix> <white><head:<player>><red><player>[<player_kills>] froze to death.";
        private String border = "<prefix> <white><head:<player>><red><player>[<player_kills>] suffocated outside the world border.";
        private String unknown = "<prefix> <white><head:<player>><red><player>[<player_kills>] died.";

        private String combatLoggerKill = "<prefix> <gray>(Combat-Logger) <white><head:<player>><red><player>[<player_kills>] was slain by <white><head:<killer>><red><killer>[<killer_kills>].";
        private String combatLoggerDeath = "<prefix> <gray>(Combat-Logger) <white><head:<player>><red><player>[<player_kills>] died.";
        private String disqualify = "<prefix> <white><head:<player>><red><player>[<player_kills>] has been disqualified.";
    }

    @Getter
    public static class LateScatter {

        private String disabled = "<prefix> <red>Late-scatter is currently disabled.";
        private String cant = "<prefix> <red>You can’t late-scatter this player.";
    }

    @Getter
    public static class ReScatter {

        private String done = "<prefix> <green>You’ve been re-scattered! You can use re-scatter <#74D2ED><amount> <green>more times.";
        private String cant = "<prefix> <red>You can no longer re-scatter.";
        private String limited = "<prefix> <red>You have reached your re-scatter limit of <#74D2ED><amount><red>.";
    }

    @Getter
    public static class Respawn {

        private String done = "<prefix> <#74D2ED><player> <white>has been respawned.";
        private String cant = "<prefix> <red>This player can’t be respawned.";
    }

    @Getter
    public static class Whitelist {

        private String on = "<prefix> <white>Whitelist has been turned <green>on <white>by <#74D2ED><player><white>.";
        private String off = "<prefix> <white>Whitelist has been turned <red>off <white>by <#74D2ED><player><white>.";
        private String empty = "<prefix> <red>Nobody is whitelisted.";
        private String playerNotWhitelisted = "<prefix> <red><player> is not whitelisted.";
        private String playerAlreadyWhitelisted = "<prefix> <red><player> is already whitelisted.";
        private String add = "<prefix> <green>You’ve added <#74D2ED><player><green> to the whitelist.";
        private String remove = "<prefix> <green>You’ve removed <#74D2ED><player><green> from the whitelist.";
        private String cancel = "<prefix> <red>You've cancelled adding a player to the whitelist.";
        private String nameNotValid = "<prefix> <red>This player name doesn't valid";
    }

    @Getter
    public static class Border {

        private String forceShrinkInvalid = "<prefix> <red>You can't set the force-shrink border to this size.";
        private String forceShrinkShrunk = "<prefix> <green>You have force-shrunk the border to <#74D2ED><size><green>.";
        private String shrinkingTime = "<aqua><b>Border</b> <white>» <white>The border will shrink to <#74D2ED><size> <white>in <#74D2ED><time><white>.";
        private String shrunk = "<aqua><b>Border</b> <white>» <white>The border has shrunk to <#74D2ED><size><white>.";
        private String permanentDay = "<#74D2ED>Permanently Day <#607B89>has been enabled!";
    }

    @Getter
    public static class Team {

        private String notFound = "<red>Team not found.";
        private String notInTeam = "<red>This player is not in a team!";
        private String inviteCant = "<red>That player already has a team or is already in your team!";
        private String inviteSend = "<white>You've invited <#74D2ED><invited><white> to join your team.";
        private String inviteReceived = "<white>You have been invited to join <#74D2ED><inviter><white>'s team.";
        private String inviteHover = "<green>Click to join";
        private String inviteAlreadySend = "<red>You have already sent an invitation to this player.";
        private String joinFailed = "<red>Joining the team failed, either the invite expired or the player doesn't have a team.";
        private String disabled = "<red>Teams are not enabled or this feature has been turned off.";
        private String full = "<red>The team is already full!";
        private String alreadyInTeam = "<white>You are already in a team.";
        private String create = "<green>You have created a team.";
        private String randomEnabled = "<green>You have enabled random teammates.";
        private String randomDisabled = "<red>You have disabled random teammates.";
        private String memberJoined = "<#74D2ED><player> <green>has joined the team!";
        private String memberLeft = "<#74D2ED><player> <white>has left the team.";
        private String sendCoords = "<gray>[<#74D2ED>Coords<gray>] <#74D2ED><player><white>'s coordinates: <gray>(<#74D2ED><x>, <y>, <z><gray>)";
        private String toggleTeamChatEnabled = "<white>You have<green> enabled<white> team chat.";
        private String toggleTeamChatDisabled = "<white>You have<red> disabled<white> team chat.";
        private String disbandedMaxSize = "<red>The max team size has been change to lower than your currently team size so your team has been disbanded.";
        private String listHeader = "<green>Team #<id> Members:";
        private String listMemberAlive = "- <green><player>";
        private String listMemberDead = "- <red><player>";
        private String requestSend = "<green>You've send request to join <target>'s team!";
        private String requestReceived = "<#74D2ED><player> <white>is requesting to join your team. <green>[Invite]";
        private String requestHover = "<green>Click to invite this player";

        private Lft lft = new Lft();

        @Getter
        public static class Lft {

            private String noTeam = "<green><b>LFT</b> <white>» <#74D2ED><player> <white>is looking for a team! <green>[Invite]";
            private String noTeamHover = "<green>Click to invite this player to your team";
            private String needTeammate = "<green><b>LFT</b> <white>» <#74D2ED><player> <white>is looking for <#74D2ED><spots> <white>more teammate! <green>[Request]";
            private String needTeammateHover = "<green>Click to request to join";
        }
    }

    @Getter
    public static class Practice {

        private String disabled = "<prefix> <white>Practice has been <red>disabled <white>by <#74D2ED><player><white>.";
        private String enabled = "<prefix> <white>Practice has been <green>enabled <white>by <#74D2ED><player><white>.";
        private String full = "<prefix> <red>Failed to join practice — the arena is full!";
        private String setMaxPlayers = "<prefix> <white>You have updated the practice max players to <#74D2ED><amount><white>.";
        private String setKit = "<prefix> <white>You have updated the practice kit to your inventory contents.";
        private String setLocation = "<prefix> <white>You have set the practice location to your current position.";
        private String isDisabled = "<prefix> <red>Practice is currently disabled.";
        private String lobbyOnly = "<red>Practice can only be enabled while the game is in the lobby.";
    }

    @Getter
    public static class Hologram {

        private String create = "<prefix> <type> <white>hologram has been created.";
        private String delete = "<prefix> <type> <white>hologram has been deleted.";
    }

    @Getter
    public static class Chat {

        private String disabled = "<prefix> <red>You cannot chat right now — chat is disabled.";
        private String mute = "<prefix> <red>Chat is now muted.";
        private String alreadyMute = "<prefix> <red>Chat is already muted.";
        private String unmute = "<prefix> <green>Chat is now unmuted.";
        private String alreadyUnmute = "<prefix> <green>Chat is already unmuted.";
    }

    @Getter
    public static class Data {

        private String decreased = "<prefix> <#74D2ED><player><white>'s <#74D2ED><data> <white>data has decreased by <#74D2ED><amount><white>.";
        private String increased = "<prefix> <#74D2ED><player><white>'s <#74D2ED><data> <white>data has increased by <#74D2ED><amount><white>.";
        private String set = "<prefix> <#74D2ED><player><white>'s <#74D2ED><data> <white>data has been set to <#74D2ED><amount><white>.";
        private String reset = "<prefix> <#74D2ED><player><white>'s data has been reset.";
    }

    @Getter
    public static class Scenario {

        private String enabled = "<gold><b>Scenario</b> <white>» <#74D2ED><scenario> <white>has been <green>enabled <white>by <#74D2ED><player><white>.";
        private String disabled = "<gold><b>Scenario</b> <white>» <#74D2ED><scenario> <white>has been <red>disabled <white>by <#74D2ED><player><white>.";
        private String notEnabled = "<gold><b>Scenario</b> <white>» <#74D2ED><scenario><red> is not enabled.";
        private String blockAction = "<gold><b>Scenario</b> <white>» <red>You cannot do this while '<scenario>' is enabled.";
        private String editScattering = "<gold><b>Scenario</b> <white>» <red>You cannot edit scenarios while players are being scattered.";
        private String incompatible = "<gold><b>Scenario</b> <white>» <red>You cannot enable <scenario> while <conflict> is active.";
        private String requires = "<gold><b>Scenario</b> <white>» <red><scenario> requires <dependency> to be enabled first.";
        private String skyHighBorder = "<gold><b>Scenario</b> <white>» <red><scenario> scenario can't enabled while starting border size is lower than 500x500.";
        private String teamOnly = "<gold><b>Scenario</b> <white>» <red><scenario> scenario can only enable in Team game.";

        private LoveAtFirstSight loveAtFirstSight = new LoveAtFirstSight();
        private UltraParanoid ultraParanoid = new UltraParanoid();
        private Timebomb timebomb = new Timebomb();
        private Safeloot safeloot = new Safeloot();
        private BlockRush blockRush = new BlockRush();
        private BetterEnchant betterEnchant = new BetterEnchant();
        private DoNotDisturb doNotDisturb = new DoNotDisturb();
        private Rvb rvb = new Rvb();
        private Bats bats = new Bats();
        private ArcaneArchives arcaneArchives = new ArcaneArchives();
        private ForbiddenAlchemy forbiddenAlchemy = new ForbiddenAlchemy();
        private NoClean noClean = new NoClean();
        private WebLimit webLimit = new WebLimit();
        private Entropy entropy = new Entropy();
        private ChumpCharity chumpCharity = new ChumpCharity();
        private PlayerSwap playerSwap = new PlayerSwap();
        private Blocked blocked = new Blocked();
        private CompanionBench companionBench = new CompanionBench();
        private SkyHigh skyHigh = new SkyHigh();
        private GapZap gapZap = new GapZap();
        private AbsorptionPartner absorptionPartner = new AbsorptionPartner();
        private Switcheroo switcheroo = new Switcheroo();
        private Homework homework = new Homework();
        private Enchantless enchantless = new Enchantless();
        private CustomCraft customCraft = new CustomCraft();

        @Getter
        public static class LoveAtFirstSight {

            private String teamWith = "<light_purple><b>LAFS</b> <white>» <green>You are now teamed with <#74D2ED><player><green>!";
            private String alreadyHaveTeam = "<light_purple><b>LAFS</b> <white>» <red>That player already has a teammate.";
        }

        @Getter
        public static class UltraParanoid {

            private String broadcast = "<gold><b>Ultra Paranoid</b> <white>» <#74D2ED><player> <white>has mined <#74D2ED><block> <white>at <#74D2ED>(<x>, <y>, <z>)";
        }

        @Getter
        public static class Timebomb {

            private String explode = "<gold><b>Timebomb</b> <white>» <red><player>'s corpse has exploded.";
        }

        @Getter
        public static class Safeloot {

            private String locked = "<aqua><b>Safeloot</b> <white>» <red>This chest is locked!";
        }

        @Getter
        public static class BlockRush {

            private String first = "<yellow><b>Block Rush</b> <white>» <green>You are the first person to mine <#74D2ED><block><green>!";
        }

        @Getter
        public static class BetterEnchant {

            private String used = "<red>Enchant removed!";
        }

        @Getter
        public static class DoNotDisturb {

            private String notLinkedTo = "<red><b>Do Not Disturb</b> <white>» You are not linked to this team.";
            private String linkedWith = "<red><b>Do Not Disturb</b> <white>» You are now linked with <red><linked><white>.";
            private String unlinkedWith = "<red><b>Do Not Disturb</b> <white>» You are now unlinked from <red><linked><white>.";
            private String bossBar = "<red><b>Do Not Disturb</b> <white>» Linked to <red><linked> <white>for <red><time>s";
        }

        @Getter
        public static class Rvb {

            private String resetCaptains = "<prefix> <red>Team captains have been reset.";
            private String assignCaptainRed = "<prefix> <green>Assigned <#74D2ED><player><green> as the <red>RED<green> captain.";
            private String assignCaptainBlue = "<prefix> <green>Assigned <#74D2ED><player><green> as the <blue>BLUE<green> captain.";
            private String alreadyHaveCaptainRed = "<prefix> <red>RED <green>team already has a captain.";
            private String alreadyHaveCaptainBlue = "<prefix> <blue>BLUE <green>team already has a captain.";
        }

        @Getter
        public static class Bats {

            private String lucky = "<gold><b>Bats</b> <white>» <green>The bat has dropped the Golden Apple!";
            private String unlucky = "<gold><b>Bats</b> <white>» <red>Unlucky for you, you have died by killing the bat.";
        }

        @Getter
        public static class ArcaneArchives {

            private String drop = "<blue><b>Arcane Archives</b> <white>» <yellow>You have received <green>1x<item><yellow> from mining Lapis Lazuli Ore.";
        }

        @Getter
        public static class ForbiddenAlchemy {

            private String drop = "<red><b>Forbidden Alchemy</b> <white>» <yellow>You have received <green>1x<item><yellow> from mining Redstone Ore.";
        }

        @Getter
        public static class NoClean {

            private String applied = "<green><b>No Clean</b> <white>» You are now protected by No Clean for 20 seconds.";
            private String expired = "<green><b>No Clean</b> <white>» You are no longer protected by No Clean!";
            private String protectedPlayer = "<green><b>No Clean</b> <white>» This player is protected by No Clean.";
            private String bossBar = "<green><b>No Clean</b> <white>» Invincible for <green><time>s";
        }

        @Getter
        public static class WebLimit {

            private String reached = "<red>You have too many webs in your inventory! They have been removed to the limit of 8.";
        }

        @Getter
        public static class Entropy {

            private String level = "<light_purple><b>Entropy</b> <white>» <red>You’ve lost 1 level.";
            private String dead = "<light_purple><b>Entropy</b> <white>» <red>You died because you had no levels left.";
        }

        @Getter
        public static class ChumpCharity {

            private String broadcast = "<dark_green><b>Chump Charity</b> <white>» <#74D2ED><player> <green>has been healed by the Chump Charity scenario!";
            private String player = "<dark_green><b>Chump Charity</b> <white>» You’ve been healed!";
        }

        @Getter
        public static class PlayerSwap {

            private String player = "<green><b>Player Swap</b> <white>» You were chosen to swap locations with <#74D2ED><player><white>.";
            private String broadcast = "<green><b>Player Swap</b> <white>» <#74D2ED><player1> <white>and <#74D2ED><player2> <white>have swapped locations!";
        }

        @Getter
        public static class Blocked {

            private String cannotBreak = "<red>Blocked is enabled, You cannot break blocks that you place.";
        }

        @Getter
        public static class CompanionBench {

            private String breakOther = "<red>You can't break Crafting Table that isn't your own.";
            private String inventoryFull = "<red>Your inventory is full!";
            private String drop = "<red>You can't drop your Crafting Table.";
            private String useOther = "<red>You can't use other Crafting Table.";
        }

        @Getter
        public static class SkyHigh {

            private String warning = "<red><bold>Please go above Y:150 to prevent this damage.";
        }

        @Getter
        public static class GapZap {

            private String lostRegen = "<red>You have lose your regeneration effect because you taking a damage.";
        }

        @Getter
        public static class AbsorptionPartner {

            private String received = "<green>You have received an absorption heart from <player>!";
        }

        @Getter
        public static class Switcheroo {

            private String switchMessage = "<aqua><b>Switcheroo</b> <white>» <gold><b>Switch!";
        }

        @Getter
        public static class Homework {

            private String passed = "<yellow><b>Homework</b> <white>» <gold><b>YOU DID THE HOMEWORK! <green>YOU GAIN 1 MORE HEART.";
            private String failed = "<yellow><b>Homework</b> <white>» <gold><b>YOU DIDN'T DO THE HOMEWORK. <red>YOU LOSE 1 HEART.";
            private String assigned = "<yellow><b>Homework</b> <white>» <green>The homework has been assigned! <gray>(<amount>x<item>)";
        }

        @Getter
        public static class Enchantless {

            private String blocked = "<red>You can't use this while Enchantless Scenario is enabled.";
        }

        @Getter
        public static class CustomCraft {

            private String limitReached = "<red>You already reached the limit of this craft!";
            private String uniqueBroadcast = "<#74D2ED><player><#607B89> has crafted the <#74D2ED><item><#607B89>! This item cannot be crafted again!";
            private String crafted = "<green>You crafted <white><item><#607B89> (<amount>/<max>)";
            private String notEnoughItems = "<red>You don't have enough item to craft this item.";
        }
    }
}
