package com.minebridge.api.component;

import com.minebridge.api.command.DiscordChannel;
import com.minebridge.api.command.DiscordMember;
import com.minebridge.api.command.DiscordRole;
import com.minebridge.api.command.DiscordUser;

import java.util.List;

/**
 * Read-only execution context for a Discord select menu interaction (string, user, role,
 * channel, or mentionable).
 */
public interface SelectMenuInteractionContext extends ComponentInteractionContext {

    /**
     * Returns the raw selected string values (for string selects) or stringified snowflake IDs
     * (for entity selects) in selection order.
     *
     * @return an unmodifiable {@link List} of selected values; never {@code null}
     */
    List<String> getSelectedValues();

    /**
     * Returns resolved {@link DiscordUser} entities for user or mentionable select menus.
     *
     * @return an unmodifiable {@link List} of selected users; empty if not applicable
     */
    List<DiscordUser> getSelectedUsers();

    /**
     * Returns resolved {@link DiscordMember} entities for user or mentionable select menus
     * invoked within a guild.
     *
     * @return an unmodifiable {@link List} of selected members; empty if not applicable
     */
    List<DiscordMember> getSelectedMembers();

    /**
     * Returns resolved {@link DiscordRole} entities for role or mentionable select menus.
     *
     * @return an unmodifiable {@link List} of selected roles; empty if not applicable
     */
    List<DiscordRole> getSelectedRoles();

    /**
     * Returns resolved {@link DiscordChannel} entities for channel select menus.
     *
     * @return an unmodifiable {@link List} of selected channels; empty if not applicable
     */
    List<DiscordChannel> getSelectedChannels();
}
