package com.minebridge.api.command;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscordChannelTypeAndPermissionsTest {

    @Test
    void channelTypeSupportsKnownConstantsAndUnknownFutureIds() {
        assertEquals(0, DiscordChannelType.GUILD_TEXT.getId());
        assertEquals(15, DiscordChannelType.GUILD_FORUM.getId());
        assertEquals(16, DiscordChannelType.GUILD_MEDIA.getId());
        assertTrue(DiscordChannelType.GUILD_TEXT.isKnown());
        assertEquals("GUILD_TEXT", DiscordChannelType.GUILD_TEXT.getName().orElseThrow());

        assertEquals(DiscordChannelType.GUILD_TEXT, DiscordChannelType.of(0));
        assertEquals(DiscordChannelType.GUILD_MEDIA, DiscordChannelType.of(16));

        DiscordChannelType futureA = DiscordChannelType.of(999);
        DiscordChannelType futureB = DiscordChannelType.of(999);
        assertFalse(futureA.isKnown());
        assertTrue(futureA.getName().isEmpty());
        assertEquals(999, futureA.getId());
        assertEquals(futureA, futureB);
        assertEquals(futureA.hashCode(), futureB.hashCode());
        assertNotEquals(futureA, DiscordChannelType.GUILD_TEXT);
    }

    @Test
    void discordPermissionsSupportsBitOperationsAndDecimalRoundTrips() {
        assertTrue(DiscordPermissions.NONE.isEmpty());
        assertEquals("0", DiscordPermissions.NONE.toDecimalString());
        assertEquals(DiscordPermissions.NONE, DiscordPermissions.fromDecimalString("0"));

        DiscordPermissions combined = DiscordPermissions.of(
                DiscordPermissions.MANAGE_MESSAGES,
                DiscordPermissions.MODERATE_MEMBERS);

        assertTrue(combined.has(DiscordPermissions.MANAGE_MESSAGES));
        assertTrue(combined.has(DiscordPermissions.MODERATE_MEMBERS));
        assertFalse(combined.has(DiscordPermissions.ADMINISTRATOR));

        // 2^13 + 2^40 = 8192 + 1099511627776 = 1099511635968
        assertEquals("1099511635968", combined.toDecimalString());
        assertEquals(combined, DiscordPermissions.fromDecimalString("1099511635968"));

        DiscordPermissions withBan = combined.with(DiscordPermissions.BAN_MEMBERS);
        assertTrue(withBan.has(DiscordPermissions.BAN_MEMBERS));
        assertEquals(combined, withBan.without(DiscordPermissions.BAN_MEMBERS));

        assertThrows(NullPointerException.class, () -> DiscordPermissions.fromBigInteger(null));
        assertThrows(IllegalArgumentException.class,
                () -> DiscordPermissions.fromBigInteger(BigInteger.valueOf(-1)));
        assertThrows(NullPointerException.class, () -> DiscordPermissions.fromDecimalString(null));
        assertThrows(IllegalArgumentException.class, () -> DiscordPermissions.fromDecimalString(""));
        assertThrows(IllegalArgumentException.class, () -> DiscordPermissions.fromDecimalString("-8"));
        assertThrows(IllegalArgumentException.class, () -> DiscordPermissions.fromDecimalString("8abc"));
    }

    @Test
    void commandPermissionsAndCommandScopeAreImmutable() {
        CommandPermissions unrestricted = CommandPermissions.unrestricted();
        assertTrue(unrestricted.getDefaultMemberPermissions().isEmpty());
        assertFalse(unrestricted.isNsfw());

        CommandPermissions restricted = CommandPermissions.builder()
                .defaultMemberPermissions(DiscordPermissions.ADMINISTRATOR)
                .nsfw(true)
                .build();
        assertEquals(DiscordPermissions.ADMINISTRATOR,
                restricted.getDefaultMemberPermissions().orElseThrow());
        assertTrue(restricted.isNsfw());

        assertTrue(CommandScope.global().isGlobal());
        assertTrue(CommandScope.global().getGuildIds().isEmpty());

        List<Long> mutableGuilds = new ArrayList<>(List.of(100L, 200L));
        CommandScope guildScope = CommandScope.guilds(mutableGuilds);
        mutableGuilds.add(300L);

        assertFalse(guildScope.isGlobal());
        assertEquals(2, guildScope.getGuildIds().size());
        assertThrows(UnsupportedOperationException.class, () -> guildScope.getGuildIds().add(400L));
        assertThrows(IllegalArgumentException.class, () -> CommandScope.guilds(List.of()));

        // Guild ID boundary checks: 0 and negatives rejected; 1 and Long.MAX_VALUE accepted
        assertEquals(1, CommandScope.guild(1L).getGuildIds().size());
        assertEquals(1, CommandScope.guild(Long.MAX_VALUE).getGuildIds().size());
        assertThrows(IllegalArgumentException.class, () -> CommandScope.guild(0L));
        assertThrows(IllegalArgumentException.class, () -> CommandScope.guild(-1L));
        assertThrows(IllegalArgumentException.class, () -> CommandScope.guild(Long.MIN_VALUE));
        assertThrows(IllegalArgumentException.class, () -> CommandScope.guilds(List.of(100L, 0L)));
        assertThrows(IllegalArgumentException.class, () -> CommandScope.guilds(List.of(100L, -5L)));
        List<Long> withNull = new ArrayList<>();
        withNull.add(100L);
        withNull.add(null);
        assertThrows(NullPointerException.class, () -> CommandScope.guilds(withNull));
    }
}
