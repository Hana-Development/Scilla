package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.MessageConfig;

import java.util.function.Supplier;

@UtilityClass
public class Message {

    public final String CHAT_BAR = "<gray><strikethrough>------------------------------------------------";
    public final String MENU_BAR = "<gray><st>------------------------";

    public String SET_SPAWN;
    public String CLEAR_LAG;
    public String WRONG_STATE;
    public String HEALTH;
    public String INVSEE_SPECTATOR_ONLY;
    public String LEADERBOARD_LOAD_FAILED;

    public String ANNOUNCE_COOLDOWN;
    public String ANNOUNCE_NO_PROXY;

    public String LOGIN_DISALLOW_WHITELIST;
    public String LOGIN_DISALLOW_SCATTER;
    public String LOGIN_DISALLOW_END;

    public String CONFIG_CHANGED;
    public String CONFIG_CHANGED_ENABLED;
    public String CONFIG_CHANGED_DISABLED;
    public String CONFIG_EDIT_NAME;

    public String SCHEDULE_NO_SCHEDULE;
    public String SCHEDULE_CANCEL;
    public String SCHEDULE_ALREADY_SET;
    public String SCHEDULE_SET;
    public String SCHEDULE_MINIMUM;
    public String SCHEDULE_CANCELLED;

    public String HOST_ALREADY_HAVE_HOST;
    public String HOST_SET_HOST;
    public String HOST_REMOVE_HOST;

    public String GRACE_PERIOD_TIME;
    public String FINAL_HEAL_TIME;
    public String REBOOT_TIME;
    public String SCATTER_TIME;
    public String SCATTER_FINISHED;
    public String START_TIME;
    public String GAME_STATED;
    public String GAME_WIN;
    public String GAME_FINAL_HEAL;
    public String GAME_PVP_ENABLED;
    public String GAME_CHAT_UNMUTED;
    public String GAME_END_KICK;
    public String GAME_POTION_NOT_ALLOWED;
    public String GAME_IPVP_FIRE_BLOCKED;
    public String GAME_IPVP_LAVA_BLOCKED;
    public String GAME_END_DISABLED;
    public String GAME_NETHER_DISABLED;
    public String GAME_NETHER_TIME_LOCKED;
    public String GAME_NETHER_BORDER_LOCKED;
    public String GAME_PEARL_OUTSIDE_BORDER;
    public String GAME_SPECTATOR_NETHER_BLOCKED;
    public String GAME_SPECTATOR_BOUND_LIMIT;
    public String BED_BOMB_DISABLED;

    public String DEATH_PLAYER_KILL;
    public String DEATH_PLAYER_KILL_PROJECTILE;
    public String DEATH_PLAYER_KILL_FALL;
    public String DEATH_PLAYER_KILL_EXPLOSION;
    public String DEATH_PLAYER_KILL_MAGIC;
    public String DEATH_PLAYER_KILL_VOID;
    public String DEATH_PLAYER_KILL_LAVA;
    public String DEATH_PLAYER_KILL_FIRE;
    public String DEATH_PLAYER_KILL_DROWN;

    public String DEATH_MOB_KILL;
    public String DEATH_MOB_KILL_PROJECTILE;
    public String DEATH_MOB_KILL_EXPLOSION;

    public String DEATH_FALL;
    public String DEATH_FIRE;
    public String DEATH_LAVA;
    public String DEATH_DROWN;
    public String DEATH_SUFFOCATION;
    public String DEATH_VOID;
    public String DEATH_EXPLOSION;
    public String DEATH_CACTUS;
    public String DEATH_STARVATION;
    public String DEATH_MAGIC;
    public String DEATH_WITHER;
    public String DEATH_LIGHTNING;
    public String DEATH_FALLING_BLOCK;
    public String DEATH_FLY_INTO_WALL;
    public String DEATH_FREEZE;
    public String DEATH_BORDER;
    public String DEATH_UNKNOWN;

    public String DEATH_COMBAT_LOGGER_KILL;
    public String DEATH_COMBAT_LOGGER_DEATH;
    public String DEATH_DISQUALIFY;

    public String LATE_SCATTER_DISABLED;
    public String LATE_SCATTER_CANT;

    public String RE_SCATTER_DONE;
    public String RE_SCATTER_CANT;
    public String RE_SCATTER_LIMITED;

    public String RESPAWN_DONE;
    public String RESPAWN_CANT;

    public String WHITELIST_ON;
    public String WHITELIST_OFF;
    public String WHITELIST_EMPTY;
    public String WHITELIST_PLAYER_NOT_WHITELISTED;
    public String WHITELIST_PLAYER_ALREADY_WHITELISTED;
    public String WHITELIST_ADD;
    public String WHITELIST_REMOVE;
    public String WHITELIST_CANCEL;
    public String WHITELIST_NAME_NOT_VALID;

    public String BORDER_FORCE_SHRINK_INVALID;
    public String BORDER_FORCE_SHRINK_SHRUNK;
    public String BORDER_SHRINKING_TIME;
    public String BORDER_SHRUNK;
    public String BORDER_PERMANENT_DAY;

    public String TEAM_NOT_FOUND;
    public String TEAM_NOT_IN_TEAM;
    public String TEAM_INVITE_CANT;
    public String TEAM_INVITE_SEND;
    public String TEAM_INVITE_RECEIVED;
    public String TEAM_INVITE_HOVER;
    public String TEAM_INVITE_ALREADY_SEND;
    public String TEAM_JOIN_FAILED;
    public String TEAM_DISABLED;
    public String TEAM_FULL;
    public String TEAM_ALREADY_IN_TEAM;
    public String TEAM_CREATE;
    public String TEAM_RANDOM_ENABLED;
    public String TEAM_RANDOM_DISABLED;
    public String TEAM_MEMBER_JOINED;
    public String TEAM_MEMBER_LEFT;
    public String TEAM_SEND_COORDS;
    public String TEAM_TOGGLE_TEAMCHAT_ENABLED;
    public String TEAM_TOGGLE_TEAMCHAT_DISABLED;
    public String TEAM_DISBANDED_MAX_SIZE;
    public String TEAM_LIST_HEADER;
    public String TEAM_LIST_MEMBER_ALIVE;
    public String TEAM_LIST_MEMBER_DEAD;
    public String TEAM_REQUEST_SEND;
    public String TEAM_REQUEST_RECEIVED;
    public String TEAM_REQUEST_HOVER;
    public String TEAM_LFT_NO_TEAM;
    public String TEAM_LFT_NO_TEAM_HOVER;
    public String TEAM_LFT_NEED_TEAMMATE;
    public String TEAM_LFT_NEED_TEAMMATE_HOVER;

    public String PRACTICE_DISABLED;
    public String PRACTICE_ENABLED;
    public String PRACTICE_FULL;
    public String PRACTICE_SET_MAX_PLAYERS;
    public String PRACTICE_SET_KIT;
    public String PRACTICE_SET_LOCATION;
    public String PRACTICE_IS_DISABLED;
    public String PRACTICE_LOBBY_ONLY;

    public String HOLOGRAM_CREATE;
    public String HOLOGRAM_DELETE;

    public String CHAT_DISABLED;
    public String CHAT_MUTE;
    public String CHAT_ALREADY_MUTE;
    public String CHAT_UNMUTE;
    public String CHAT_ALREADY_UNMUTE;

    public String DATA_DECREASED;
    public String DATA_INCREASED;
    public String DATA_SET;
    public String DATA_RESET;

    public String SCENARIO_ENABLED;
    public String SCENARIO_DISABLED;
    public String SCENARIO_NOT_ENABLED;
    public String SCENARIO_BLOCK_ACTION;
    public String SCENARIO_EDIT_SCATTERING;
    public String SCENARIO_INCOMPATIBLE;
    public String SCENARIO_REQUIRES;
    public String SCENARIO_SKY_HIGH_BORDER;
    public String SCENARIO_TEAM_ONLY;

    public String LOVE_AT_FIRST_SIGHT_TEAM_WITH;
    public String LOVE_AT_FIRST_SIGHT_ALREADY_HAVE_TEAM;

    public String ULTRA_PARANOID_BROADCAST;

    public String TIMEBOMB_EXPLODE;

    public String SAFELOOT_LOCKED;

    public String BLOCK_RUSH_FIRST;

    public String BETTER_ENCHANT_USED;

    public String DO_NOT_DISTURB_NOT_LINKED_TO;
    public String DO_NOT_DISTURB_LINKED_WITH;
    public String DO_NOT_DISTURB_UNLINKED_WITH;

    public String RVB_RESET_CAPTAINS;
    public String RVB_ASSIGN_CAPTAIN_RED;
    public String RVB_ASSIGN_CAPTAIN_BLUE;
    public String RVB_ALREADY_HAVE_CAPTAIN_RED;
    public String RVB_ALREADY_HAVE_CAPTAIN_BLUE;

    public String BATS_LUCKY;
    public String BATS_UNLUCKY;

    public String ARCANE_ARCHIVES_DROP;

    public String FORBIDDEN_ALCHEMY_DROP;

    public String NO_CLEAN_APPLIED;
    public String NO_CLEAN_EXPIRED;
    public String NO_CLEAN_PROTECTED;

    public String WEB_LIMIT_REACHED;

    public String ENTROPY_LEVEL;
    public String ENTROPY_DEAD;

    public String CHUMP_CHARITY_BROADCAST;
    public String CHUMP_CHARITY_PLAYER;

    public String PLAYER_SWAP_PLAYER;
    public String PLAYER_SWAP_BROADCAST;

    public String BLOCKED_CANNOT_BREAK;

    public String COMPANION_BENCH_BREAK_OTHER;
    public String COMPANION_BENCH_INVENTORY_FULL;
    public String COMPANION_BENCH_DROP;
    public String COMPANION_BENCH_USE_OTHER;

    public String SKY_HIGH_WARNING;

    public String GAP_ZAP_LOST_REGEN;

    public String ABSORPTION_PARTNER_RECEIVED;

    public String SWITCHEROO_SWITCH;

    public String HOMEWORK_PASSED;
    public String HOMEWORK_FAILED;
    public String HOMEWORK_ASSIGNED;

    public String ENCHANTLESS_BLOCKED;

    public String CUSTOM_CRAFT_LIMIT_REACHED;
    public String CUSTOM_CRAFT_UNIQUE_BROADCAST;
    public String CUSTOM_CRAFT_CRAFTED;
    public String CUSTOM_CRAFT_NOT_ENOUGH_ITEMS;

    public String AUTOSTART_ANNOUNCE_MESSAGE;

    public void init(MessageConfig messageConfig, MainConfig mainConfig) {
        String announceMessage = mainConfig != null
                        && mainConfig.getAutoStart() != null
                        && mainConfig.getAutoStart().getAnnounce() != null
                ? mainConfig.getAutoStart().getAnnounce().getMessage()
                : new MainConfig.AutoStart.Announce().getMessage();
        init(messageConfig, announceMessage);
    }

    public void init(MessageConfig messageConfig, String autoStartAnnounceMessage) {
        String prefix = messageConfig.getPrefix();

        MessageConfig.General general = section(messageConfig.getGeneral(), MessageConfig.General::new);
        SET_SPAWN = format(general.getSetSpawn(), prefix);
        CLEAR_LAG = format(general.getClearLag(), prefix);
        WRONG_STATE = format(general.getWrongState(), prefix);
        HEALTH = format(general.getHealth(), prefix);
        INVSEE_SPECTATOR_ONLY = format(general.getInvseeSpectatorOnly(), prefix);
        LEADERBOARD_LOAD_FAILED = format(general.getLeaderboardLoadFailed(), prefix);

        MessageConfig.Announce announce = section(messageConfig.getAnnounce(), MessageConfig.Announce::new);
        ANNOUNCE_COOLDOWN = format(announce.getCooldown(), prefix);
        ANNOUNCE_NO_PROXY = format(announce.getNoProxy(), prefix);

        MessageConfig.Login login = section(messageConfig.getLogin(), MessageConfig.Login::new);
        LOGIN_DISALLOW_WHITELIST = format(login.getDisallowWhitelist(), prefix);
        LOGIN_DISALLOW_SCATTER = format(login.getDisallowScatter(), prefix);
        LOGIN_DISALLOW_END = format(login.getDisallowEnd(), prefix);

        MessageConfig.Config config = section(messageConfig.getConfig(), MessageConfig.Config::new);
        CONFIG_CHANGED = format(config.getChanged(), prefix);
        CONFIG_CHANGED_ENABLED = format(config.getChangedEnabled(), prefix);
        CONFIG_CHANGED_DISABLED = format(config.getChangedDisabled(), prefix);
        CONFIG_EDIT_NAME = format(config.getEditName(), prefix);

        MessageConfig.Schedule schedule = section(messageConfig.getSchedule(), MessageConfig.Schedule::new);
        SCHEDULE_NO_SCHEDULE = format(schedule.getNoSchedule(), prefix);
        SCHEDULE_CANCEL = format(schedule.getCancel(), prefix);
        SCHEDULE_ALREADY_SET = format(schedule.getAlreadySet(), prefix);
        SCHEDULE_SET = format(schedule.getSet(), prefix);
        SCHEDULE_MINIMUM = format(schedule.getMinimum(), prefix);
        SCHEDULE_CANCELLED = format(schedule.getCancelled(), prefix);

        MessageConfig.Host host = section(messageConfig.getHost(), MessageConfig.Host::new);
        HOST_ALREADY_HAVE_HOST = format(host.getAlreadyHaveHost(), prefix);
        HOST_SET_HOST = format(host.getSetHost(), prefix);
        HOST_REMOVE_HOST = format(host.getRemoveHost(), prefix);

        MessageConfig.Game game = section(messageConfig.getGame(), MessageConfig.Game::new);
        GRACE_PERIOD_TIME = format(game.getGracePeriodTime(), prefix);
        FINAL_HEAL_TIME = format(game.getFinalHealTime(), prefix);
        REBOOT_TIME = format(game.getRebootTime(), prefix);
        SCATTER_TIME = format(game.getScatterTime(), prefix);
        SCATTER_FINISHED = format(game.getScatterFinished(), prefix);
        START_TIME = format(game.getStartTime(), prefix);
        GAME_STATED = format(game.getStarted(), prefix);
        GAME_WIN = format(game.getWin(), prefix);
        GAME_FINAL_HEAL = format(game.getFinalHeal(), prefix);
        GAME_PVP_ENABLED = format(game.getPvpEnabled(), prefix);
        GAME_CHAT_UNMUTED = format(game.getChatUnmuted(), prefix);
        GAME_END_KICK = format(game.getEndKick(), prefix);
        GAME_POTION_NOT_ALLOWED = format(game.getPotionNotAllowed(), prefix);
        GAME_IPVP_FIRE_BLOCKED = format(game.getIpvpFireBlocked(), prefix);
        GAME_IPVP_LAVA_BLOCKED = format(game.getIpvpLavaBlocked(), prefix);
        GAME_END_DISABLED = format(game.getEndDisabled(), prefix);
        GAME_NETHER_DISABLED = format(game.getNetherDisabled(), prefix);
        GAME_NETHER_TIME_LOCKED = format(game.getNetherTimeLocked(), prefix);
        GAME_NETHER_BORDER_LOCKED = format(game.getNetherBorderLocked(), prefix);
        GAME_PEARL_OUTSIDE_BORDER = format(game.getPearlOutsideBorder(), prefix);
        GAME_SPECTATOR_NETHER_BLOCKED = format(game.getSpectatorNetherBlocked(), prefix);
        GAME_SPECTATOR_BOUND_LIMIT = format(game.getSpectatorBoundLimit(), prefix);
        BED_BOMB_DISABLED = format(game.getBedBombDisabled(), prefix);

        MessageConfig.Death death = section(messageConfig.getDeath(), MessageConfig.Death::new);
        DEATH_PLAYER_KILL = format(death.getPlayerKill(), prefix);
        DEATH_PLAYER_KILL_PROJECTILE = format(death.getPlayerKillProjectile(), prefix);
        DEATH_PLAYER_KILL_FALL = format(death.getPlayerKillFall(), prefix);
        DEATH_PLAYER_KILL_EXPLOSION = format(death.getPlayerKillExplosion(), prefix);
        DEATH_PLAYER_KILL_MAGIC = format(death.getPlayerKillMagic(), prefix);
        DEATH_PLAYER_KILL_VOID = format(death.getPlayerKillVoid(), prefix);
        DEATH_PLAYER_KILL_LAVA = format(death.getPlayerKillLava(), prefix);
        DEATH_PLAYER_KILL_FIRE = format(death.getPlayerKillFire(), prefix);
        DEATH_PLAYER_KILL_DROWN = format(death.getPlayerKillDrown(), prefix);

        DEATH_MOB_KILL = format(death.getMobKill(), prefix);
        DEATH_MOB_KILL_PROJECTILE = format(death.getMobKillProjectile(), prefix);
        DEATH_MOB_KILL_EXPLOSION = format(death.getMobKillExplosion(), prefix);

        DEATH_FALL = format(death.getFall(), prefix);
        DEATH_FIRE = format(death.getFire(), prefix);
        DEATH_LAVA = format(death.getLava(), prefix);
        DEATH_DROWN = format(death.getDrown(), prefix);
        DEATH_SUFFOCATION = format(death.getSuffocation(), prefix);
        DEATH_VOID = format(death.getVoidDeath(), prefix);
        DEATH_EXPLOSION = format(death.getExplosion(), prefix);
        DEATH_CACTUS = format(death.getCactus(), prefix);
        DEATH_STARVATION = format(death.getStarvation(), prefix);
        DEATH_MAGIC = format(death.getMagic(), prefix);
        DEATH_WITHER = format(death.getWither(), prefix);
        DEATH_LIGHTNING = format(death.getLightning(), prefix);
        DEATH_FALLING_BLOCK = format(death.getFallingBlock(), prefix);
        DEATH_FLY_INTO_WALL = format(death.getFlyIntoWall(), prefix);
        DEATH_FREEZE = format(death.getFreeze(), prefix);
        DEATH_BORDER = format(death.getBorder(), prefix);
        DEATH_UNKNOWN = format(death.getUnknown(), prefix);

        DEATH_COMBAT_LOGGER_KILL = format(death.getCombatLoggerKill(), prefix);
        DEATH_COMBAT_LOGGER_DEATH = format(death.getCombatLoggerDeath(), prefix);
        DEATH_DISQUALIFY = format(death.getDisqualify(), prefix);

        MessageConfig.LateScatter lateScatter = section(messageConfig.getLateScatter(), MessageConfig.LateScatter::new);
        LATE_SCATTER_DISABLED = format(lateScatter.getDisabled(), prefix);
        LATE_SCATTER_CANT = format(lateScatter.getCant(), prefix);

        MessageConfig.ReScatter reScatter = section(messageConfig.getReScatter(), MessageConfig.ReScatter::new);
        RE_SCATTER_DONE = format(reScatter.getDone(), prefix);
        RE_SCATTER_CANT = format(reScatter.getCant(), prefix);
        RE_SCATTER_LIMITED = format(reScatter.getLimited(), prefix);

        MessageConfig.Respawn respawn = section(messageConfig.getRespawn(), MessageConfig.Respawn::new);
        RESPAWN_DONE = format(respawn.getDone(), prefix);
        RESPAWN_CANT = format(respawn.getCant(), prefix);

        MessageConfig.Whitelist whitelist = section(messageConfig.getWhitelist(), MessageConfig.Whitelist::new);
        WHITELIST_ON = format(whitelist.getOn(), prefix);
        WHITELIST_OFF = format(whitelist.getOff(), prefix);
        WHITELIST_EMPTY = format(whitelist.getEmpty(), prefix);
        WHITELIST_PLAYER_NOT_WHITELISTED = format(whitelist.getPlayerNotWhitelisted(), prefix);
        WHITELIST_PLAYER_ALREADY_WHITELISTED = format(whitelist.getPlayerAlreadyWhitelisted(), prefix);
        WHITELIST_ADD = format(whitelist.getAdd(), prefix);
        WHITELIST_REMOVE = format(whitelist.getRemove(), prefix);
        WHITELIST_CANCEL = format(whitelist.getCancel(), prefix);
        WHITELIST_NAME_NOT_VALID = format(whitelist.getNameNotValid(), prefix);

        MessageConfig.Border border = section(messageConfig.getBorder(), MessageConfig.Border::new);
        BORDER_FORCE_SHRINK_INVALID = format(border.getForceShrinkInvalid(), prefix);
        BORDER_FORCE_SHRINK_SHRUNK = format(border.getForceShrinkShrunk(), prefix);
        BORDER_SHRINKING_TIME = format(border.getShrinkingTime(), prefix);
        BORDER_SHRUNK = format(border.getShrunk(), prefix);
        BORDER_PERMANENT_DAY = format(border.getPermanentDay(), prefix);

        MessageConfig.Team team = section(messageConfig.getTeam(), MessageConfig.Team::new);
        TEAM_NOT_FOUND = format(team.getNotFound(), prefix);
        TEAM_NOT_IN_TEAM = format(team.getNotInTeam(), prefix);
        TEAM_INVITE_CANT = format(team.getInviteCant(), prefix);
        TEAM_INVITE_SEND = format(team.getInviteSend(), prefix);
        TEAM_INVITE_RECEIVED = format(team.getInviteReceived(), prefix);
        TEAM_INVITE_HOVER = format(team.getInviteHover(), prefix);
        TEAM_INVITE_ALREADY_SEND = format(team.getInviteAlreadySend(), prefix);
        TEAM_JOIN_FAILED = format(team.getJoinFailed(), prefix);
        TEAM_DISABLED = format(team.getDisabled(), prefix);
        TEAM_FULL = format(team.getFull(), prefix);
        TEAM_ALREADY_IN_TEAM = format(team.getAlreadyInTeam(), prefix);
        TEAM_CREATE = format(team.getCreate(), prefix);
        TEAM_RANDOM_ENABLED = format(team.getRandomEnabled(), prefix);
        TEAM_RANDOM_DISABLED = format(team.getRandomDisabled(), prefix);
        TEAM_MEMBER_JOINED = format(team.getMemberJoined(), prefix);
        TEAM_MEMBER_LEFT = format(team.getMemberLeft(), prefix);
        TEAM_SEND_COORDS = format(team.getSendCoords(), prefix);
        TEAM_TOGGLE_TEAMCHAT_ENABLED = format(team.getToggleTeamChatEnabled(), prefix);
        TEAM_TOGGLE_TEAMCHAT_DISABLED = format(team.getToggleTeamChatDisabled(), prefix);
        TEAM_DISBANDED_MAX_SIZE = format(team.getDisbandedMaxSize(), prefix);
        TEAM_LIST_HEADER = format(team.getListHeader(), prefix);
        TEAM_LIST_MEMBER_ALIVE = format(team.getListMemberAlive(), prefix);
        TEAM_LIST_MEMBER_DEAD = format(team.getListMemberDead(), prefix);
        TEAM_REQUEST_SEND = format(team.getRequestSend(), prefix);
        TEAM_REQUEST_RECEIVED = format(team.getRequestReceived(), prefix);
        TEAM_REQUEST_HOVER = format(team.getRequestHover(), prefix);

        MessageConfig.Team.Lft lft = section(team.getLft(), MessageConfig.Team.Lft::new);
        TEAM_LFT_NO_TEAM = format(lft.getNoTeam(), prefix);
        TEAM_LFT_NO_TEAM_HOVER = format(lft.getNoTeamHover(), prefix);
        TEAM_LFT_NEED_TEAMMATE = format(lft.getNeedTeammate(), prefix);
        TEAM_LFT_NEED_TEAMMATE_HOVER = format(lft.getNeedTeammateHover(), prefix);

        MessageConfig.Practice practice = section(messageConfig.getPractice(), MessageConfig.Practice::new);
        PRACTICE_DISABLED = format(practice.getDisabled(), prefix);
        PRACTICE_ENABLED = format(practice.getEnabled(), prefix);
        PRACTICE_FULL = format(practice.getFull(), prefix);
        PRACTICE_SET_MAX_PLAYERS = format(practice.getSetMaxPlayers(), prefix);
        PRACTICE_SET_KIT = format(practice.getSetKit(), prefix);
        PRACTICE_SET_LOCATION = format(practice.getSetLocation(), prefix);
        PRACTICE_IS_DISABLED = format(practice.getIsDisabled(), prefix);
        PRACTICE_LOBBY_ONLY = format(practice.getLobbyOnly(), prefix);

        MessageConfig.Hologram hologram = section(messageConfig.getHologram(), MessageConfig.Hologram::new);
        HOLOGRAM_CREATE = format(hologram.getCreate(), prefix);
        HOLOGRAM_DELETE = format(hologram.getDelete(), prefix);

        MessageConfig.Chat chat = section(messageConfig.getChat(), MessageConfig.Chat::new);
        CHAT_DISABLED = format(chat.getDisabled(), prefix);
        CHAT_MUTE = format(chat.getMute(), prefix);
        CHAT_ALREADY_MUTE = format(chat.getAlreadyMute(), prefix);
        CHAT_UNMUTE = format(chat.getUnmute(), prefix);
        CHAT_ALREADY_UNMUTE = format(chat.getAlreadyUnmute(), prefix);

        MessageConfig.Data data = section(messageConfig.getData(), MessageConfig.Data::new);
        DATA_DECREASED = format(data.getDecreased(), prefix);
        DATA_INCREASED = format(data.getIncreased(), prefix);
        DATA_SET = format(data.getSet(), prefix);
        DATA_RESET = format(data.getReset(), prefix);

        MessageConfig.Scenario scenario = section(messageConfig.getScenario(), MessageConfig.Scenario::new);
        SCENARIO_ENABLED = format(scenario.getEnabled(), prefix);
        SCENARIO_DISABLED = format(scenario.getDisabled(), prefix);
        SCENARIO_NOT_ENABLED = format(scenario.getNotEnabled(), prefix);
        SCENARIO_BLOCK_ACTION = format(scenario.getBlockAction(), prefix);
        SCENARIO_EDIT_SCATTERING = format(scenario.getEditScattering(), prefix);
        SCENARIO_INCOMPATIBLE = format(scenario.getIncompatible(), prefix);
        SCENARIO_REQUIRES = format(scenario.getRequires(), prefix);
        SCENARIO_SKY_HIGH_BORDER = format(scenario.getSkyHighBorder(), prefix);
        SCENARIO_TEAM_ONLY = format(scenario.getTeamOnly(), prefix);

        MessageConfig.Scenario.LoveAtFirstSight lafs =
                section(scenario.getLoveAtFirstSight(), MessageConfig.Scenario.LoveAtFirstSight::new);
        LOVE_AT_FIRST_SIGHT_TEAM_WITH = format(lafs.getTeamWith(), prefix);
        LOVE_AT_FIRST_SIGHT_ALREADY_HAVE_TEAM = format(lafs.getAlreadyHaveTeam(), prefix);

        MessageConfig.Scenario.UltraParanoid ultraParanoid =
                section(scenario.getUltraParanoid(), MessageConfig.Scenario.UltraParanoid::new);
        ULTRA_PARANOID_BROADCAST = format(ultraParanoid.getBroadcast(), prefix);

        MessageConfig.Scenario.Timebomb timebomb =
                section(scenario.getTimebomb(), MessageConfig.Scenario.Timebomb::new);
        TIMEBOMB_EXPLODE = format(timebomb.getExplode(), prefix);

        MessageConfig.Scenario.Safeloot safeloot =
                section(scenario.getSafeloot(), MessageConfig.Scenario.Safeloot::new);
        SAFELOOT_LOCKED = format(safeloot.getLocked(), prefix);

        MessageConfig.Scenario.BlockRush blockRush =
                section(scenario.getBlockRush(), MessageConfig.Scenario.BlockRush::new);
        BLOCK_RUSH_FIRST = format(blockRush.getFirst(), prefix);

        MessageConfig.Scenario.BetterEnchant betterEnchant =
                section(scenario.getBetterEnchant(), MessageConfig.Scenario.BetterEnchant::new);
        BETTER_ENCHANT_USED = format(betterEnchant.getUsed(), prefix);

        MessageConfig.Scenario.DoNotDisturb dnd =
                section(scenario.getDoNotDisturb(), MessageConfig.Scenario.DoNotDisturb::new);
        DO_NOT_DISTURB_NOT_LINKED_TO = format(dnd.getNotLinkedTo(), prefix);
        DO_NOT_DISTURB_LINKED_WITH = format(dnd.getLinkedWith(), prefix);
        DO_NOT_DISTURB_UNLINKED_WITH = format(dnd.getUnlinkedWith(), prefix);

        MessageConfig.Scenario.Rvb rvb = section(scenario.getRvb(), MessageConfig.Scenario.Rvb::new);
        RVB_RESET_CAPTAINS = format(rvb.getResetCaptains(), prefix);
        RVB_ASSIGN_CAPTAIN_RED = format(rvb.getAssignCaptainRed(), prefix);
        RVB_ASSIGN_CAPTAIN_BLUE = format(rvb.getAssignCaptainBlue(), prefix);
        RVB_ALREADY_HAVE_CAPTAIN_RED = format(rvb.getAlreadyHaveCaptainRed(), prefix);
        RVB_ALREADY_HAVE_CAPTAIN_BLUE = format(rvb.getAlreadyHaveCaptainBlue(), prefix);

        MessageConfig.Scenario.Bats bats = section(scenario.getBats(), MessageConfig.Scenario.Bats::new);
        BATS_LUCKY = format(bats.getLucky(), prefix);
        BATS_UNLUCKY = format(bats.getUnlucky(), prefix);

        MessageConfig.Scenario.ArcaneArchives arcaneArchives =
                section(scenario.getArcaneArchives(), MessageConfig.Scenario.ArcaneArchives::new);
        ARCANE_ARCHIVES_DROP = format(arcaneArchives.getDrop(), prefix);

        MessageConfig.Scenario.ForbiddenAlchemy forbiddenAlchemy =
                section(scenario.getForbiddenAlchemy(), MessageConfig.Scenario.ForbiddenAlchemy::new);
        FORBIDDEN_ALCHEMY_DROP = format(forbiddenAlchemy.getDrop(), prefix);

        MessageConfig.Scenario.NoClean noClean =
                section(scenario.getNoClean(), MessageConfig.Scenario.NoClean::new);
        NO_CLEAN_APPLIED = format(noClean.getApplied(), prefix);
        NO_CLEAN_EXPIRED = format(noClean.getExpired(), prefix);
        NO_CLEAN_PROTECTED = format(noClean.getProtectedPlayer(), prefix);

        MessageConfig.Scenario.WebLimit webLimit =
                section(scenario.getWebLimit(), MessageConfig.Scenario.WebLimit::new);
        WEB_LIMIT_REACHED = format(webLimit.getReached(), prefix);

        MessageConfig.Scenario.Entropy entropy =
                section(scenario.getEntropy(), MessageConfig.Scenario.Entropy::new);
        ENTROPY_LEVEL = format(entropy.getLevel(), prefix);
        ENTROPY_DEAD = format(entropy.getDead(), prefix);

        MessageConfig.Scenario.ChumpCharity chumpCharity =
                section(scenario.getChumpCharity(), MessageConfig.Scenario.ChumpCharity::new);
        CHUMP_CHARITY_BROADCAST = format(chumpCharity.getBroadcast(), prefix);
        CHUMP_CHARITY_PLAYER = format(chumpCharity.getPlayer(), prefix);

        MessageConfig.Scenario.PlayerSwap playerSwap =
                section(scenario.getPlayerSwap(), MessageConfig.Scenario.PlayerSwap::new);
        PLAYER_SWAP_PLAYER = format(playerSwap.getPlayer(), prefix);
        PLAYER_SWAP_BROADCAST = format(playerSwap.getBroadcast(), prefix);

        MessageConfig.Scenario.Blocked blocked =
                section(scenario.getBlocked(), MessageConfig.Scenario.Blocked::new);
        BLOCKED_CANNOT_BREAK = format(blocked.getCannotBreak(), prefix);

        MessageConfig.Scenario.CompanionBench companionBench =
                section(scenario.getCompanionBench(), MessageConfig.Scenario.CompanionBench::new);
        COMPANION_BENCH_BREAK_OTHER = format(companionBench.getBreakOther(), prefix);
        COMPANION_BENCH_INVENTORY_FULL = format(companionBench.getInventoryFull(), prefix);
        COMPANION_BENCH_DROP = format(companionBench.getDrop(), prefix);
        COMPANION_BENCH_USE_OTHER = format(companionBench.getUseOther(), prefix);

        MessageConfig.Scenario.SkyHigh skyHigh =
                section(scenario.getSkyHigh(), MessageConfig.Scenario.SkyHigh::new);
        SKY_HIGH_WARNING = format(skyHigh.getWarning(), prefix);

        MessageConfig.Scenario.GapZap gapZap =
                section(scenario.getGapZap(), MessageConfig.Scenario.GapZap::new);
        GAP_ZAP_LOST_REGEN = format(gapZap.getLostRegen(), prefix);

        MessageConfig.Scenario.AbsorptionPartner absorptionPartner =
                section(scenario.getAbsorptionPartner(), MessageConfig.Scenario.AbsorptionPartner::new);
        ABSORPTION_PARTNER_RECEIVED = format(absorptionPartner.getReceived(), prefix);

        MessageConfig.Scenario.Switcheroo switcheroo =
                section(scenario.getSwitcheroo(), MessageConfig.Scenario.Switcheroo::new);
        SWITCHEROO_SWITCH = format(switcheroo.getSwitchMessage(), prefix);

        MessageConfig.Scenario.Homework homework =
                section(scenario.getHomework(), MessageConfig.Scenario.Homework::new);
        HOMEWORK_PASSED = format(homework.getPassed(), prefix);
        HOMEWORK_FAILED = format(homework.getFailed(), prefix);
        HOMEWORK_ASSIGNED = format(homework.getAssigned(), prefix);

        MessageConfig.Scenario.Enchantless enchantless =
                section(scenario.getEnchantless(), MessageConfig.Scenario.Enchantless::new);
        ENCHANTLESS_BLOCKED = format(enchantless.getBlocked(), prefix);

        MessageConfig.Scenario.CustomCraft customCraft =
                section(scenario.getCustomCraft(), MessageConfig.Scenario.CustomCraft::new);
        CUSTOM_CRAFT_LIMIT_REACHED = format(customCraft.getLimitReached(), prefix);
        CUSTOM_CRAFT_UNIQUE_BROADCAST = format(customCraft.getUniqueBroadcast(), prefix);
        CUSTOM_CRAFT_CRAFTED = format(customCraft.getCrafted(), prefix);
        CUSTOM_CRAFT_NOT_ENOUGH_ITEMS = format(customCraft.getNotEnoughItems(), prefix);

        AUTOSTART_ANNOUNCE_MESSAGE = format(autoStartAnnounceMessage, prefix);
    }

    private <T> T section(T value, Supplier<T> fallback) {
        return value != null ? value : fallback.get();
    }

    private String format(String text, String prefix) {
        if (text == null) {
            return "";
        }

        return text.replace("<prefix>", prefix != null ? prefix : "");
    }
}
