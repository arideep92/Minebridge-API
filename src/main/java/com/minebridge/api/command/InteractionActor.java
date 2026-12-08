package com.minebridge.api.command;

import java.util.Objects;
import java.util.Optional;

/**
 * Immutable representation of the Discord actor who initiated an interaction.
 *
 * @param user the invoking {@link DiscordUser}; never {@code null}
 * @param member the invoking {@link DiscordMember} when invoked in a guild context, or
 *        {@link Optional#empty()} in DMs or when member data is unavailable
 */
public record InteractionActor(
        DiscordUser user,
        Optional<DiscordMember> member) {

    /**
     * Validates actor fields.
     */
    public InteractionActor {
        Objects.requireNonNull(user, "user must not be null");
        Objects.requireNonNull(member, "member must not be null");
    }
}
