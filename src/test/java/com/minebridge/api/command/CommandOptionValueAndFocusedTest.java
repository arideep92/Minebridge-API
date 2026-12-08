package com.minebridge.api.command;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CommandOptionValueAndFocusedTest {

    private static final long MIN_SAFE = -9_007_199_254_740_991L;
    private static final long MAX_SAFE = 9_007_199_254_740_991L;

    @Test
    void supportsAllNineCommandOptionValueVariants() {
        DiscordUser user = new DiscordUser(10L, "steve", Optional.empty(), false);
        DiscordMember member = new DiscordMember(100L, Optional.empty(), Set.of(), Optional.empty(), Optional.empty());
        DiscordChannel channel = new DiscordChannel(20L, Optional.of("chat"), DiscordChannelType.GUILD_TEXT);
        DiscordRole role = new DiscordRole(30L, "VIP", 1);
        DiscordAttachment attachment = new DiscordAttachment(
                40L, "img.png", "https://cdn.discordapp.com/img.png", 1024L, Optional.of("image/png"));

        assertEquals(CommandOptionType.STRING, new CommandOptionValue.StringValue("s", "hi").type());
        assertEquals(CommandOptionType.INTEGER, new CommandOptionValue.IntegerValue("i", MAX_SAFE).type());
        assertEquals(CommandOptionType.NUMBER, new CommandOptionValue.NumberValue("n", 3.14).type());
        assertEquals(CommandOptionType.BOOLEAN, new CommandOptionValue.BooleanValue("b", true).type());
        assertEquals(CommandOptionType.USER,
                new CommandOptionValue.UserValue("u", 10L, Optional.of(user), Optional.of(member)).type());
        assertEquals(CommandOptionType.CHANNEL,
                new CommandOptionValue.ChannelValue("c", 20L, Optional.of(channel)).type());
        assertEquals(CommandOptionType.ROLE,
                new CommandOptionValue.RoleValue("r", 30L, Optional.of(role)).type());
        assertEquals(CommandOptionType.MENTIONABLE,
                new CommandOptionValue.MentionableValue(
                        "m", 30L, MentionableTargetType.ROLE, Optional.empty(), Optional.empty(), Optional.of(role)).type());
        assertEquals(CommandOptionType.ATTACHMENT,
                new CommandOptionValue.AttachmentValue("a", attachment).type());
    }

    @Test
    void supportsUnresolvedEntitiesAndRejectsMismatchedIds() {
        CommandOptionValue.UserValue unresolvedUser =
                new CommandOptionValue.UserValue("u", 99L, Optional.empty(), Optional.empty());
        assertEquals(99L, unresolvedUser.userId());
        assertTrue(unresolvedUser.user().isEmpty());

        CommandOptionValue.ChannelValue unresolvedChannel =
                new CommandOptionValue.ChannelValue("c", 88L, Optional.empty());
        assertEquals(88L, unresolvedChannel.channelId());

        CommandOptionValue.RoleValue unresolvedRole =
                new CommandOptionValue.RoleValue("r", 77L, Optional.empty());
        assertEquals(77L, unresolvedRole.roleId());

        DiscordUser user10 = new DiscordUser(10L, "steve", Optional.empty(), false);
        DiscordMember member = new DiscordMember(100L, Optional.empty(), Set.of(), Optional.empty(), Optional.empty());

        // Member without user rejected
        assertThrows(IllegalArgumentException.class, () -> new CommandOptionValue.UserValue(
                "u", 10L, Optional.empty(), Optional.of(member)));

        // Mismatched userId vs DiscordUser.id() rejected
        assertThrows(IllegalArgumentException.class, () -> new CommandOptionValue.UserValue(
                "u", 99L, Optional.of(user10), Optional.empty()));

        DiscordChannel channel20 = new DiscordChannel(20L, Optional.empty(), DiscordChannelType.GUILD_TEXT);
        assertThrows(IllegalArgumentException.class, () -> new CommandOptionValue.ChannelValue(
                "c", 99L, Optional.of(channel20)));

        DiscordRole role30 = new DiscordRole(30L, "Mod", 1);
        assertThrows(IllegalArgumentException.class, () -> new CommandOptionValue.RoleValue(
                "r", 99L, Optional.of(role30)));
    }

    @Test
    void enforcesMentionableInvariants() {
        DiscordUser user10 = new DiscordUser(10L, "steve", Optional.empty(), false);
        DiscordMember member = new DiscordMember(100L, Optional.empty(), Set.of(), Optional.empty(), Optional.empty());
        DiscordRole role30 = new DiscordRole(30L, "Mod", 1);

        // Valid UNKNOWN with no resolved entities
        CommandOptionValue.MentionableValue unknown = new CommandOptionValue.MentionableValue(
                "m", 55L, MentionableTargetType.UNKNOWN, Optional.empty(), Optional.empty(), Optional.empty());
        assertEquals(55L, unknown.targetId());

        // USER target with role present rejected
        assertThrows(IllegalArgumentException.class, () -> new CommandOptionValue.MentionableValue(
                "m", 10L, MentionableTargetType.USER, Optional.of(user10), Optional.empty(), Optional.of(role30)));

        // USER target with member but no user rejected
        assertThrows(IllegalArgumentException.class, () -> new CommandOptionValue.MentionableValue(
                "m", 10L, MentionableTargetType.USER, Optional.empty(), Optional.of(member), Optional.empty()));

        // ROLE target with user present rejected
        assertThrows(IllegalArgumentException.class, () -> new CommandOptionValue.MentionableValue(
                "m", 30L, MentionableTargetType.ROLE, Optional.of(user10), Optional.empty(), Optional.of(role30)));

        // UNKNOWN target with any entity present rejected
        assertThrows(IllegalArgumentException.class, () -> new CommandOptionValue.MentionableValue(
                "m", 30L, MentionableTargetType.UNKNOWN, Optional.empty(), Optional.empty(), Optional.of(role30)));
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void rejectsNonFiniteNumbersAndUnsafeIntegers(double nonFinite) {
        assertThrows(IllegalArgumentException.class,
                () -> new CommandOptionValue.NumberValue("n", nonFinite));
        assertThrows(IllegalArgumentException.class,
                () -> new FocusedOptionValue.NumberFocusedValue("n", nonFinite));

        assertThrows(IllegalArgumentException.class,
                () -> new CommandOptionValue.IntegerValue("i", MIN_SAFE - 1));
        assertThrows(IllegalArgumentException.class,
                () -> new CommandOptionValue.IntegerValue("i", MAX_SAFE + 1));
        assertThrows(IllegalArgumentException.class,
                () -> new FocusedOptionValue.IntegerFocusedValue("i", MAX_SAFE + 1));
    }

    @Test
    void focusedOptionValuePreservesActualTypes() {
        FocusedOptionValue.StringFocusedValue sf = new FocusedOptionValue.StringFocusedValue("q", "hel");
        FocusedOptionValue.IntegerFocusedValue ifv = new FocusedOptionValue.IntegerFocusedValue("count", 42L);
        FocusedOptionValue.NumberFocusedValue nf = new FocusedOptionValue.NumberFocusedValue("ratio", 0.75);

        assertEquals(CommandOptionType.STRING, sf.type());
        assertEquals("hel", sf.value());
        assertEquals(CommandOptionType.INTEGER, ifv.type());
        assertEquals(42L, ifv.value());
        assertEquals(CommandOptionType.NUMBER, nf.type());
        assertEquals(0.75, nf.value());
    }
}
