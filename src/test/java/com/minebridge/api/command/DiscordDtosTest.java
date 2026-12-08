package com.minebridge.api.command;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscordDtosTest {

    @Test
    void discordUserValidatesSnowflakeAndFields() {
        DiscordUser user = new DiscordUser(123456789L, "steve", Optional.of("Steve"), false);
        assertEquals(123456789L, user.id());
        assertEquals("steve", user.username());
        assertEquals("Steve", user.globalName().orElseThrow());
        assertFalse(user.bot());

        DiscordUser partial = new DiscordUser(1L, "bot_user", Optional.empty(), true);
        assertTrue(partial.globalName().isEmpty());
        assertTrue(partial.bot());

        assertThrows(IllegalArgumentException.class,
                () -> new DiscordUser(0L, "steve", Optional.empty(), false));
        assertThrows(IllegalArgumentException.class,
                () -> new DiscordUser(-1L, "steve", Optional.empty(), false));
        assertThrows(IllegalArgumentException.class,
                () -> new DiscordUser(1L, "   ", Optional.empty(), false));
        assertThrows(NullPointerException.class,
                () -> new DiscordUser(1L, null, Optional.empty(), false));
    }

    @Test
    void discordMemberValidatesGuildRoleIdsAndDefensivelyCopies() {
        Set<Long> mutableRoles = new HashSet<>(Set.of(10L, 20L));
        Instant joined = Instant.parse("2025-01-01T00:00:00Z");

        DiscordMember member = new DiscordMember(
                500L,
                Optional.of("AdminSteve"),
                mutableRoles,
                Optional.of(DiscordPermissions.MANAGE_GUILD),
                Optional.of(joined));

        mutableRoles.add(30L);

        assertEquals(500L, member.guildId());
        assertEquals(2, member.roleIds().size());
        assertTrue(member.permissions().isPresent());
        assertEquals(joined, member.joinedAt().orElseThrow());
        assertThrows(UnsupportedOperationException.class, () -> member.roleIds().add(40L));

        // Partial member without permissions/nickname/joinedAt
        DiscordMember partial = new DiscordMember(
                500L, Optional.empty(), Set.of(), Optional.empty(), Optional.empty());
        assertTrue(partial.permissions().isEmpty());

        assertThrows(IllegalArgumentException.class,
                () -> new DiscordMember(0L, Optional.empty(), Set.of(), Optional.empty(), Optional.empty()));
        assertThrows(IllegalArgumentException.class,
                () -> new DiscordMember(500L, Optional.empty(), Set.of(0L), Optional.empty(), Optional.empty()));
        assertThrows(IllegalArgumentException.class,
                () -> new DiscordMember(500L, Optional.empty(), Set.of(-5L), Optional.empty(), Optional.empty()));

        Set<Long> roleIdsWithNull = new HashSet<>();
        roleIdsWithNull.add(10L);
        roleIdsWithNull.add(null);
        assertThrows(NullPointerException.class,
                () -> new DiscordMember(500L, Optional.empty(), roleIdsWithNull, Optional.empty(), Optional.empty()));
    }

    @Test
    void discordGuildChannelRoleAttachmentAndActorValidation() {
        DiscordGuild guild = new DiscordGuild(100L, Optional.of("MineBridge"));
        DiscordGuild partialGuild = new DiscordGuild(100L, Optional.empty());
        assertEquals(guild.id(), partialGuild.id());
        assertNotEquals(guild, partialGuild);
        assertThrows(IllegalArgumentException.class, () -> new DiscordGuild(0L, Optional.empty()));

        DiscordChannel channel = new DiscordChannel(200L, Optional.of("general"), DiscordChannelType.GUILD_TEXT);
        assertEquals(DiscordChannelType.GUILD_TEXT, channel.type());
        assertThrows(IllegalArgumentException.class,
                () -> new DiscordChannel(-1L, Optional.empty(), DiscordChannelType.DM));

        DiscordRole role = new DiscordRole(300L, "Moderator", 5);
        assertEquals("Moderator", role.name());
        assertThrows(IllegalArgumentException.class, () -> new DiscordRole(0L, "Mod", 1));
        assertThrows(IllegalArgumentException.class, () -> new DiscordRole(300L, "  ", 1));

        DiscordAttachment attachment = new DiscordAttachment(
                400L, "log.txt", "https://cdn.discordapp.com/log.txt", 0L, Optional.of("text/plain"));
        assertEquals(0L, attachment.sizeBytes());
        DiscordAttachment large = new DiscordAttachment(
                401L, "big.bin", "https://cdn.discordapp.com/big.bin", Long.MAX_VALUE, Optional.empty());
        assertEquals(Long.MAX_VALUE, large.sizeBytes());
        assertThrows(IllegalArgumentException.class, () -> new DiscordAttachment(
                400L, "log.txt", "https://cdn.discordapp.com/log.txt", -1L, Optional.empty()));

        DiscordUser user = new DiscordUser(1L, "steve", Optional.empty(), false);
        InteractionActor dmActor = new InteractionActor(user, Optional.empty());
        assertTrue(dmActor.member().isEmpty());
        assertThrows(NullPointerException.class, () -> new InteractionActor(null, Optional.empty()));
    }
}
