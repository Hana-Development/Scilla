package org.hanayori.scilla.team.invitation;

import org.hanayori.scilla.utils.cooldown.Cooldown;

import java.util.function.Consumer;

public class TeamInvitationCooldown extends Cooldown<TeamInvitation> {

    public TeamInvitationCooldown(long defaultCooldown, Consumer<TeamInvitation> removalListener) {
        super(defaultCooldown, removalListener);
    }
}
