package org.hanayori.scilla.utils;

import lombok.experimental.UtilityClass;
import org.hanayori.scilla.Scilla;
import org.hanayori.scilla.config.impl.MainConfig;
import org.hanayori.scilla.config.impl.MessageConfig;

@UtilityClass
public class Message {

    public final String CHAT_BAR = "<gray><strikethrough>------------------------------------------------";
    public final String MENU_BAR = "<gray><st>------------------------";

    public String SET_SPAWN;
    public String CLEAR_LAG;
    public String WRONG_STATE;
    public String HEALTH;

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

    public String TEAM_NOT_FOUND;
    public String TEAM_NOT_IN_TEAM;
    public String TEAM_INVITE_CANT;
    public String TEAM_INVITE_SEND;
    public String TEAM_INVITE_RECEIVED;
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

    public String PRACTICE_DISABLED;
    public String PRACTICE_ENABLED;
    public String PRACTICE_FULL;
    public String PRACTICE_SET_MAX_PLAYERS;
    public String PRACTICE_SET_KIT;
    public String PRACTICE_SET_LOCATION;
    public String PRACTICE_IS_DISABLED;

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

    public String BED_BOMB_DISABLED;

    public String SCENARIO_ENABLED;
    public String SCENARIO_DISABLED;
    public String SCENARIO_NOT_ENABLED;
    public String SCENARIO_BLOCK_ACTION;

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

    public String AUTOSTART_ANNOUNCE_MESSAGE;

    static {
        MessageConfig messageConfig = Scilla.getService(MessageConfig.class);
        MainConfig mainConfig = Scilla.getService(MainConfig.class);
        String prefix = messageConfig.getPrefix();

        SET_SPAWN = format(messageConfig.getSetSpawn(), prefix);
        CLEAR_LAG = format(messageConfig.getClearLag(), prefix);
        WRONG_STATE = format(messageConfig.getWrongState(), prefix);
        HEALTH = format(messageConfig.getHealth(), prefix);

        LOGIN_DISALLOW_WHITELIST = format(messageConfig.getLoginDisallowWhitelist(), prefix);
        LOGIN_DISALLOW_SCATTER = format(messageConfig.getLoginDisallowScatter(), prefix);
        LOGIN_DISALLOW_END = format(messageConfig.getLoginDisallowEnd(), prefix);

        CONFIG_CHANGED = format(messageConfig.getConfigChanged(), prefix);
        CONFIG_CHANGED_ENABLED = format(messageConfig.getConfigChangedEnabled(), prefix);
        CONFIG_CHANGED_DISABLED = format(messageConfig.getConfigChangedDisabled(), prefix);
        CONFIG_EDIT_NAME = format(messageConfig.getConfigEditName(), prefix);

        SCHEDULE_NO_SCHEDULE = format(messageConfig.getScheduleNoSchedule(), prefix);
        SCHEDULE_CANCEL = format(messageConfig.getScheduleCancel(), prefix);
        SCHEDULE_ALREADY_SET = format(messageConfig.getScheduleAlreadySet(), prefix);
        SCHEDULE_SET = format(messageConfig.getScheduleSet(), prefix);
        SCHEDULE_MINIMUM = format(messageConfig.getScheduleMinimum(), prefix);

        HOST_ALREADY_HAVE_HOST = format(messageConfig.getHostAlreadyHaveHost(), prefix);
        HOST_SET_HOST = format(messageConfig.getHostSetHost(), prefix);
        HOST_REMOVE_HOST = format(messageConfig.getHostRemoveHost(), prefix);

        GRACE_PERIOD_TIME = format(messageConfig.getGracePeriodTime(), prefix);
        FINAL_HEAL_TIME = format(messageConfig.getFinalHealTime(), prefix);
        REBOOT_TIME = format(messageConfig.getRebootTime(), prefix);
        SCATTER_TIME = format(messageConfig.getScatterTime(), prefix);
        SCATTER_FINISHED = format(messageConfig.getScatterFinished(), prefix);
        START_TIME = format(messageConfig.getStartTime(), prefix);
        GAME_STATED = format(messageConfig.getGameStarted(), prefix);

        LATE_SCATTER_DISABLED = format(messageConfig.getLateScatterDisabled(), prefix);
        LATE_SCATTER_CANT = format(messageConfig.getLateScatterCant(), prefix);

        RE_SCATTER_DONE = format(messageConfig.getReScatterDone(), prefix);
        RE_SCATTER_CANT = format(messageConfig.getReScatterCant(), prefix);
        RE_SCATTER_LIMITED = format(messageConfig.getReScatterLimited(), prefix);

        RESPAWN_DONE = format(messageConfig.getRespawnDone(), prefix);
        RESPAWN_CANT = format(messageConfig.getRespawnCant(), prefix);

        WHITELIST_ON = format(messageConfig.getWhitelistOn(), prefix);
        WHITELIST_OFF = format(messageConfig.getWhitelistOff(), prefix);
        WHITELIST_EMPTY = format(messageConfig.getWhitelistEmpty(), prefix);
        WHITELIST_PLAYER_NOT_WHITELISTED = format(messageConfig.getWhitelistPlayerNotWhitelisted(), prefix);
        WHITELIST_PLAYER_ALREADY_WHITELISTED =
                format(messageConfig.getWhitelistPlayerAlreadyWhitelisted(), prefix);
        WHITELIST_ADD = format(messageConfig.getWhitelistAdd(), prefix);
        WHITELIST_REMOVE = format(messageConfig.getWhitelistRemove(), prefix);
        WHITELIST_CANCEL = format(messageConfig.getWhitelistCancel(), prefix);
        WHITELIST_NAME_NOT_VALID = format(messageConfig.getWhitelistNameNotValid(), prefix);

        BORDER_FORCE_SHRINK_INVALID = format(messageConfig.getBorderForceShrinkInvalid(), prefix);
        BORDER_FORCE_SHRINK_SHRUNK = format(messageConfig.getBorderForceShrinkShrunk(), prefix);
        BORDER_SHRINKING_TIME = format(messageConfig.getBorderShrinkingTime(), prefix);
        BORDER_SHRUNK = format(messageConfig.getBorderShrunk(), prefix);

        TEAM_NOT_FOUND = format(messageConfig.getTeamNotFound(), prefix);
        TEAM_NOT_IN_TEAM = format(messageConfig.getTeamNotInTeam(), prefix);
        TEAM_INVITE_CANT = format(messageConfig.getTeamInviteCant(), prefix);
        TEAM_INVITE_SEND = format(messageConfig.getTeamInviteSend(), prefix);
        TEAM_INVITE_RECEIVED = format(messageConfig.getTeamInviteReceived(), prefix);
        TEAM_INVITE_ALREADY_SEND = format(messageConfig.getTeamInviteAlreadySend(), prefix);
        TEAM_JOIN_FAILED = format(messageConfig.getTeamJoinFailed(), prefix);
        TEAM_DISABLED = format(messageConfig.getTeamDisabled(), prefix);
        TEAM_FULL = format(messageConfig.getTeamFull(), prefix);
        TEAM_ALREADY_IN_TEAM = format(messageConfig.getTeamAlreadyInTeam(), prefix);
        TEAM_CREATE = format(messageConfig.getTeamCreate(), prefix);
        TEAM_RANDOM_ENABLED = format(messageConfig.getTeamRandomEnabled(), prefix);
        TEAM_RANDOM_DISABLED = format(messageConfig.getTeamRandomDisabled(), prefix);
        TEAM_MEMBER_JOINED = format(messageConfig.getTeamMemberJoined(), prefix);
        TEAM_MEMBER_LEFT = format(messageConfig.getTeamMemberLeft(), prefix);
        TEAM_SEND_COORDS = format(messageConfig.getTeamSendCoords(), prefix);
        TEAM_TOGGLE_TEAMCHAT_ENABLED = format(messageConfig.getTeamToggleTeamChatEnabled(), prefix);
        TEAM_TOGGLE_TEAMCHAT_DISABLED = format(messageConfig.getTeamToggleTeamChatDisabled(), prefix);

        PRACTICE_DISABLED = format(messageConfig.getPracticeDisabled(), prefix);
        PRACTICE_ENABLED = format(messageConfig.getPracticeEnabled(), prefix);
        PRACTICE_FULL = format(messageConfig.getPracticeFull(), prefix);
        PRACTICE_SET_MAX_PLAYERS = format(messageConfig.getPracticeSetMaxPlayers(), prefix);
        PRACTICE_SET_KIT = format(messageConfig.getPracticeSetKit(), prefix);
        PRACTICE_SET_LOCATION = format(messageConfig.getPracticeSetLocation(), prefix);
        PRACTICE_IS_DISABLED = format(messageConfig.getPracticeIsDisabled(), prefix);

        HOLOGRAM_CREATE = format(messageConfig.getHologramCreate(), prefix);
        HOLOGRAM_DELETE = format(messageConfig.getHologramDelete(), prefix);

        CHAT_DISABLED = format(messageConfig.getChatDisabled(), prefix);
        CHAT_MUTE = format(messageConfig.getChatMute(), prefix);
        CHAT_ALREADY_MUTE = format(messageConfig.getChatAlreadyMute(), prefix);
        CHAT_UNMUTE = format(messageConfig.getChatUnmute(), prefix);
        CHAT_ALREADY_UNMUTE = format(messageConfig.getChatAlreadyUnmute(), prefix);

        DATA_DECREASED = format(messageConfig.getDataDecreased(), prefix);
        DATA_INCREASED = format(messageConfig.getDataIncreased(), prefix);
        DATA_SET = format(messageConfig.getDataSet(), prefix);
        DATA_RESET = format(messageConfig.getDataReset(), prefix);

        BED_BOMB_DISABLED = format(messageConfig.getBedBombDisabled(), prefix);

        SCENARIO_ENABLED = format(messageConfig.getScenarioEnabled(), prefix);
        SCENARIO_DISABLED = format(messageConfig.getScenarioDisabled(), prefix);
        SCENARIO_NOT_ENABLED = format(messageConfig.getScenarioNotEnabled(), prefix);
        SCENARIO_BLOCK_ACTION = format(messageConfig.getScenarioBlockAction(), prefix);

        LOVE_AT_FIRST_SIGHT_TEAM_WITH = format(messageConfig.getLoveAtFirstSightTeamWith(), prefix);
        LOVE_AT_FIRST_SIGHT_ALREADY_HAVE_TEAM =
                format(messageConfig.getLoveAtFirstSightAlreadyHaveTeam(), prefix);

        ULTRA_PARANOID_BROADCAST = format(messageConfig.getUltraParanoidBroadcast(), prefix);

        TIMEBOMB_EXPLODE = format(messageConfig.getTimebombExplode(), prefix);

        SAFELOOT_LOCKED = format(messageConfig.getSafelootLocked(), prefix);

        BLOCK_RUSH_FIRST = format(messageConfig.getBlockRushFirst(), prefix);

        BETTER_ENCHANT_USED = format(messageConfig.getBetterEnchantUsed(), prefix);

        DO_NOT_DISTURB_NOT_LINKED_TO = format(messageConfig.getDoNotDisturbNotLinkedTo(), prefix);
        DO_NOT_DISTURB_LINKED_WITH = format(messageConfig.getDoNotDisturbLinkedWith(), prefix);
        DO_NOT_DISTURB_UNLINKED_WITH = format(messageConfig.getDoNotDisturbUnlinkedWith(), prefix);

        RVB_RESET_CAPTAINS = format(messageConfig.getRvbResetCaptains(), prefix);
        RVB_ASSIGN_CAPTAIN_RED = format(messageConfig.getRvbAssignCaptainRed(), prefix);
        RVB_ASSIGN_CAPTAIN_BLUE = format(messageConfig.getRvbAssignCaptainBlue(), prefix);
        RVB_ALREADY_HAVE_CAPTAIN_RED = format(messageConfig.getRvbAlreadyHaveCaptainRed(), prefix);
        RVB_ALREADY_HAVE_CAPTAIN_BLUE = format(messageConfig.getRvbAlreadyHaveCaptainBlue(), prefix);

        BATS_LUCKY = format(messageConfig.getBatsLucky(), prefix);
        BATS_UNLUCKY = format(messageConfig.getBatsUnlucky(), prefix);

        ARCANE_ARCHIVES_DROP = format(messageConfig.getArcaneArchivesDrop(), prefix);

        FORBIDDEN_ALCHEMY_DROP = format(messageConfig.getForbiddenAlchemyDrop(), prefix);

        NO_CLEAN_APPLIED = format(messageConfig.getNoCleanApplied(), prefix);
        NO_CLEAN_EXPIRED = format(messageConfig.getNoCleanExpired(), prefix);
        NO_CLEAN_PROTECTED = format(messageConfig.getNoCleanProtected(), prefix);

        WEB_LIMIT_REACHED = format(messageConfig.getWebLimitReached(), prefix);

        ENTROPY_LEVEL = format(messageConfig.getEntropyLevel(), prefix);
        ENTROPY_DEAD = format(messageConfig.getEntropyDead(), prefix);

        CHUMP_CHARITY_BROADCAST = format(messageConfig.getChumpCharityBroadcast(), prefix);
        CHUMP_CHARITY_PLAYER = format(messageConfig.getChumpCharityPlayer(), prefix);

        PLAYER_SWAP_PLAYER = format(messageConfig.getPlayerSwapPlayer(), prefix);
        PLAYER_SWAP_BROADCAST = format(messageConfig.getPlayerSwapBroadcast(), prefix);

        AUTOSTART_ANNOUNCE_MESSAGE =
                format(mainConfig.getAutoStart().getAnnounce().getMessage(), prefix);
    }

    private String format(String text, String prefix) {
        if (text == null) {
            return "";
        }

        return text.replace("<prefix>", prefix != null ? prefix : "");
    }
}
