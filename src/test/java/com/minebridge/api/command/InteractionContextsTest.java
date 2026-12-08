package com.minebridge.api.command;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InteractionContextsTest {

    @Test
    void typedOptionGettersReturnValuesEmptyOrThrowOnWrongType() {
        DiscordUser user = new DiscordUser(10L, "steve", Optional.empty(), false);
        DiscordChannel channel = new DiscordChannel(20L, Optional.of("general"), DiscordChannelType.GUILD_TEXT);
        DiscordRole role = new DiscordRole(30L, "Admin", 10);
        DiscordAttachment attachment = new DiscordAttachment(
                40L, "data.json", "https://cdn.discordapp.com/data.json", 512L, Optional.empty());

        Map<String, CommandOptionValue> options = Map.of(
                "str", new CommandOptionValue.StringValue("str", "hello"),
                "int", new CommandOptionValue.IntegerValue("int", 42L),
                "num", new CommandOptionValue.NumberValue("num", 1.25),
                "bool", new CommandOptionValue.BooleanValue("bool", true),
                "usr", new CommandOptionValue.UserValue("usr", 10L, Optional.of(user), Optional.empty()),
                "chan", new CommandOptionValue.ChannelValue("chan", 20L, Optional.of(channel)),
                "role", new CommandOptionValue.RoleValue("role", 30L, Optional.of(role)),
                "ment", new CommandOptionValue.MentionableValue(
                        "ment", 10L, MentionableTargetType.USER, Optional.of(user), Optional.empty(), Optional.empty()),
                "att", new CommandOptionValue.AttachmentValue("att", attachment)
        );

        SlashCommandContext ctx = new StubSlashCommandContext(
                1001L,
                "admin",
                Optional.of("user"),
                Optional.of("inspect"),
                CommandScope.guild(500L),
                Optional.of(IntegrationType.GUILD_INSTALL),
                Optional.of(InteractionContext.GUILD),
                new InteractionActor(user, Optional.empty()),
                Optional.of(new DiscordGuild(500L, Optional.of("Server"))),
                Optional.of(channel),
                "en-US",
                Optional.of(DiscordLocale.ENGLISH_US),
                Optional.of("de"),
                Optional.of(DiscordLocale.GERMAN),
                Instant.now(),
                options);

        assertEquals("hello", ctx.getStringOption("str").orElseThrow());
        assertEquals(42L, ctx.getIntegerOption("int").orElseThrow());
        assertEquals(1.25, ctx.getNumberOption("num").orElseThrow());
        assertTrue(ctx.getBooleanOption("bool").orElseThrow());
        assertEquals(10L, ctx.getUserOption("usr").orElseThrow().userId());
        assertEquals(20L, ctx.getChannelOption("chan").orElseThrow().channelId());
        assertEquals(30L, ctx.getRoleOption("role").orElseThrow().roleId());
        assertEquals(MentionableTargetType.USER, ctx.getMentionableOption("ment").orElseThrow().targetType());
        assertEquals("data.json", ctx.getAttachmentOption("att").orElseThrow().fileName());

        // Missing / unknown option returns empty for all nine typed getters
        assertTrue(ctx.getStringOption("missing").isEmpty());
        assertTrue(ctx.getIntegerOption("missing").isEmpty());
        assertTrue(ctx.getNumberOption("missing").isEmpty());
        assertTrue(ctx.getBooleanOption("missing").isEmpty());
        assertTrue(ctx.getUserOption("missing").isEmpty());
        assertTrue(ctx.getChannelOption("missing").isEmpty());
        assertTrue(ctx.getRoleOption("missing").isEmpty());
        assertTrue(ctx.getMentionableOption("missing").isEmpty());
        assertTrue(ctx.getAttachmentOption("missing").isEmpty());

        // Wrong type throws IllegalArgumentException for all nine typed getters
        assertThrows(IllegalArgumentException.class, () -> ctx.getStringOption("int"));
        assertThrows(IllegalArgumentException.class, () -> ctx.getIntegerOption("str"));
        assertThrows(IllegalArgumentException.class, () -> ctx.getNumberOption("str"));
        assertThrows(IllegalArgumentException.class, () -> ctx.getBooleanOption("num"));
        assertThrows(IllegalArgumentException.class, () -> ctx.getUserOption("str"));
        assertThrows(IllegalArgumentException.class, () -> ctx.getChannelOption("str"));
        assertThrows(IllegalArgumentException.class, () -> ctx.getRoleOption("str"));
        assertThrows(IllegalArgumentException.class, () -> ctx.getMentionableOption("str"));
        assertThrows(IllegalArgumentException.class, () -> ctx.getAttachmentOption("str"));

        // Null option name throws NullPointerException
        assertThrows(NullPointerException.class, () -> ctx.getStringOption(null));
    }

    @Test
    void slashCommandContextSupportsUnavailableChannelMetadata() {
        DiscordUser user = new DiscordUser(10L, "steve", Optional.empty(), false);
        SlashCommandContext dmCtx = new StubSlashCommandContext(
                1002L,
                "ping",
                Optional.empty(),
                Optional.empty(),
                CommandScope.global(),
                Optional.of(IntegrationType.USER_INSTALL),
                Optional.of(InteractionContext.BOT_DM),
                new InteractionActor(user, Optional.empty()),
                Optional.empty(),
                Optional.empty(),
                "en-US",
                Optional.of(DiscordLocale.ENGLISH_US),
                Optional.empty(),
                Optional.empty(),
                Instant.now(),
                Map.of());

        assertTrue(dmCtx.getGuild().isEmpty());
        assertTrue(dmCtx.getChannel().isEmpty());
        assertEquals(InteractionContext.BOT_DM, dmCtx.getInteractionContext().orElseThrow());
        assertEquals(AcknowledgementState.PENDING, dmCtx.getResponder().getAcknowledgementState());
    }

    @Test
    void supportsDmUserInstallAndAutocompleteLocaleConsistency() {
        DiscordUser user = new DiscordUser(10L, "steve", Optional.empty(), false);
        InteractionActor dmActor = new InteractionActor(user, Optional.empty());

        AutocompleteContext ac = new StubAutocompleteContext(
                2002L,
                "lookup",
                Optional.empty(),
                Optional.empty(),
                CommandScope.global(),
                Optional.of(IntegrationType.USER_INSTALL),
                Optional.of(InteractionContext.BOT_DM),
                dmActor,
                Optional.empty(),
                Optional.empty(),
                "xx-FUTURE",
                Optional.empty(),
                Optional.empty(),
                Optional.empty(),
                Instant.now(),
                new FocusedOptionValue.IntegerFocusedValue("limit", 15L),
                Map.of("server", new CommandOptionValue.StringValue("server", "survival")));

        assertEquals(IntegrationType.USER_INSTALL, ac.getIntegrationType().orElseThrow());
        assertEquals(InteractionContext.BOT_DM, ac.getInteractionContext().orElseThrow());
        assertTrue(ac.getGuild().isEmpty());
        assertTrue(ac.getChannel().isEmpty());
        assertEquals("xx-FUTURE", ac.getInteractionLocaleTag());
        assertTrue(ac.getInteractionLocale().isEmpty());
        assertEquals(15L, ((FocusedOptionValue.IntegerFocusedValue) ac.getFocusedOption()).value());
        assertTrue(ac.getEnteredOption("limit").isEmpty());
        assertTrue(ac.getEnteredOption("server").isPresent());
    }

    private record StubSlashCommandContext(
            long getInteractionId,
            String getCommandName,
            Optional<String> getSubcommandGroup,
            Optional<String> getSubcommandName,
            CommandScope getScope,
            Optional<IntegrationType> getIntegrationType,
            Optional<InteractionContext> getInteractionContext,
            InteractionActor getActor,
            Optional<DiscordGuild> getGuild,
            Optional<DiscordChannel> getChannel,
            String getInteractionLocaleTag,
            Optional<DiscordLocale> getInteractionLocale,
            Optional<String> getGuildLocaleTag,
            Optional<DiscordLocale> getGuildLocale,
            Instant getCreatedAt,
            Map<String, CommandOptionValue> getOptions) implements SlashCommandContext {

        @Override
        public InteractionResponder getResponder() {
            return NoopInteractionResponder.INSTANCE;
        }
    }

    private record StubAutocompleteContext(
            long getInteractionId,
            String getCommandName,
            Optional<String> getSubcommandGroup,
            Optional<String> getSubcommandName,
            CommandScope getScope,
            Optional<IntegrationType> getIntegrationType,
            Optional<InteractionContext> getInteractionContext,
            InteractionActor getActor,
            Optional<DiscordGuild> getGuild,
            Optional<DiscordChannel> getChannel,
            String getInteractionLocaleTag,
            Optional<DiscordLocale> getInteractionLocale,
            Optional<String> getGuildLocaleTag,
            Optional<DiscordLocale> getGuildLocale,
            Instant getCreatedAt,
            FocusedOptionValue getFocusedOption,
            Map<String, CommandOptionValue> getEnteredOptions) implements AutocompleteContext {

        @Override
        public AutocompleteResponder getResponder() {
            return NoopAutocompleteResponder.INSTANCE;
        }
    }

    private enum NoopInteractionResponder implements InteractionResponder {
        INSTANCE;

        @Override
        public AcknowledgementState getAcknowledgementState() {
            return AcknowledgementState.PENDING;
        }

        @Override
        public AckDeadlineState getAckDeadlineState() {
            return AckDeadlineState.WITHIN_DEADLINE;
        }

        @Override
        public TokenState getTokenState() {
            return TokenState.BEFORE_ACK;
        }

        @Override
        public CompletionStage<Void> reply(CommandReply reply, ResponseVisibility visibility) {
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<Void> deferReply(ResponseVisibility visibility) {
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<Void> editOriginal(CommandReply reply) {
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<Void> deleteOriginal() {
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<Void> sendFollowup(CommandReply reply, ResponseVisibility visibility) {
            return CompletableFuture.completedFuture(null);
        }
    }

    private enum NoopAutocompleteResponder implements AutocompleteResponder {
        INSTANCE;

        @Override
        public AcknowledgementState getAcknowledgementState() {
            return AcknowledgementState.PENDING;
        }

        @Override
        public AckDeadlineState getAckDeadlineState() {
            return AckDeadlineState.WITHIN_DEADLINE;
        }

        @Override
        public CompletionStage<Void> respond(List<CommandChoice> choices) {
            return CompletableFuture.completedFuture(null);
        }
    }
}
