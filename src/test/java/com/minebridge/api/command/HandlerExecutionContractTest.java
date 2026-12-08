package com.minebridge.api.command;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HandlerExecutionContractTest {

    @Test
    void slashCommandHandlerComposesWithInteractionResponder() {
        RecordingInteractionResponder responder = new RecordingInteractionResponder();
        SlashCommandContext context = createSlashContext(responder);

        SlashCommandHandler handler = ctx -> ctx.getResponder()
                .deferReply(ResponseVisibility.EPHEMERAL)
                .thenCompose(ignored -> ctx.getResponder().editOriginal(CommandReply.text("Done")));

        handler.handle(context).toCompletableFuture().join();

        assertEquals(List.of("defer:EPHEMERAL", "edit:Done"), responder.events);
        assertEquals(AcknowledgementState.REPLIED, responder.getAcknowledgementState());
    }

    @Test
    void autocompleteHandlerComposesWithAutocompleteResponder() {
        RecordingAutocompleteResponder responder = new RecordingAutocompleteResponder();
        AutocompleteContext context = createAutocompleteContext(responder);

        AutocompleteHandler handler = ctx -> ctx.getResponder().respond(List.of(
                CommandChoice.ofString("Survival", "survival"),
                CommandChoice.ofString("Creative", "creative")));

        handler.handle(context).toCompletableFuture().join();

        assertEquals(2, responder.choices.size());
        assertEquals(AcknowledgementState.REPLIED, responder.getAcknowledgementState());
    }

    @Test
    void handlerSupportsSynchronousThrowNullAndExceptionalStage() {
        SlashCommandContext context = createSlashContext(new RecordingInteractionResponder());

        SlashCommandHandler syncThrowing = ctx -> {
            throw new IllegalStateException("boom");
        };
        assertThrows(IllegalStateException.class, () -> syncThrowing.handle(context));

        SlashCommandHandler nullReturning = ctx -> null;
        assertNull(nullReturning.handle(context));

        SlashCommandHandler failingAsync = ctx -> CompletableFuture.failedFuture(
                new InteractionDeliveryException(
                        InteractionFailureReason.DISCORD_API_ERROR, "Delivery failed"));
        CompletionException ex = assertThrows(
                CompletionException.class,
                () -> failingAsync.handle(context).toCompletableFuture().join());
        assertTrue(ex.getCause() instanceof InteractionDeliveryException);
        assertEquals(
                InteractionFailureReason.DISCORD_API_ERROR,
                ((InteractionDeliveryException) ex.getCause()).getReason());
    }

    @Test
    void customCompletionStageWithoutToCompletableFutureCanBeGuarded() {
        CompletionStage<Void> customStage = new UnsupportedConversionStage();
        SlashCommandHandler handler = ctx -> customStage;

        CompletionStage<Void> returned = handler.handle(createSlashContext(new RecordingInteractionResponder()));
        assertSame(customStage, returned);
        assertThrows(UnsupportedOperationException.class, returned::toCompletableFuture);
    }

    private static SlashCommandContext createSlashContext(InteractionResponder responder) {
        DiscordUser user = new DiscordUser(1L, "steve", Optional.empty(), false);
        return new SlashCommandContext() {
            @Override
            public long getInteractionId() {
                return 100L;
            }

            @Override
            public String getCommandName() {
                return "test";
            }

            @Override
            public Optional<String> getSubcommandGroup() {
                return Optional.empty();
            }

            @Override
            public Optional<String> getSubcommandName() {
                return Optional.empty();
            }

            @Override
            public CommandScope getScope() {
                return CommandScope.global();
            }

            @Override
            public Optional<IntegrationType> getIntegrationType() {
                return Optional.empty();
            }

            @Override
            public Optional<InteractionContext> getInteractionContext() {
                return Optional.empty();
            }

            @Override
            public InteractionActor getActor() {
                return new InteractionActor(user, Optional.empty());
            }

            @Override
            public Optional<DiscordGuild> getGuild() {
                return Optional.empty();
            }

            @Override
            public Optional<DiscordChannel> getChannel() {
                return Optional.empty();
            }

            @Override
            public String getInteractionLocaleTag() {
                return "en-US";
            }

            @Override
            public Optional<DiscordLocale> getInteractionLocale() {
                return Optional.of(DiscordLocale.ENGLISH_US);
            }

            @Override
            public Optional<String> getGuildLocaleTag() {
                return Optional.empty();
            }

            @Override
            public Optional<DiscordLocale> getGuildLocale() {
                return Optional.empty();
            }

            @Override
            public Instant getCreatedAt() {
                return Instant.EPOCH;
            }

            @Override
            public InteractionResponder getResponder() {
                return responder;
            }

            @Override
            public Map<String, CommandOptionValue> getOptions() {
                return Map.of();
            }
        };
    }

    private static AutocompleteContext createAutocompleteContext(AutocompleteResponder responder) {
        DiscordUser user = new DiscordUser(1L, "steve", Optional.empty(), false);
        return new AutocompleteContext() {
            @Override
            public long getInteractionId() {
                return 200L;
            }

            @Override
            public String getCommandName() {
                return "server";
            }

            @Override
            public Optional<String> getSubcommandGroup() {
                return Optional.empty();
            }

            @Override
            public Optional<String> getSubcommandName() {
                return Optional.empty();
            }

            @Override
            public CommandScope getScope() {
                return CommandScope.global();
            }

            @Override
            public Optional<IntegrationType> getIntegrationType() {
                return Optional.empty();
            }

            @Override
            public Optional<InteractionContext> getInteractionContext() {
                return Optional.empty();
            }

            @Override
            public InteractionActor getActor() {
                return new InteractionActor(user, Optional.empty());
            }

            @Override
            public Optional<DiscordGuild> getGuild() {
                return Optional.empty();
            }

            @Override
            public Optional<DiscordChannel> getChannel() {
                return Optional.empty();
            }

            @Override
            public String getInteractionLocaleTag() {
                return "en-US";
            }

            @Override
            public Optional<DiscordLocale> getInteractionLocale() {
                return Optional.of(DiscordLocale.ENGLISH_US);
            }

            @Override
            public Optional<String> getGuildLocaleTag() {
                return Optional.empty();
            }

            @Override
            public Optional<DiscordLocale> getGuildLocale() {
                return Optional.empty();
            }

            @Override
            public Instant getCreatedAt() {
                return Instant.EPOCH;
            }

            @Override
            public AutocompleteResponder getResponder() {
                return responder;
            }

            @Override
            public FocusedOptionValue getFocusedOption() {
                return new FocusedOptionValue.StringFocusedValue("world", "sur");
            }

            @Override
            public Map<String, CommandOptionValue> getEnteredOptions() {
                return Map.of();
            }
        };
    }

    private static final class RecordingInteractionResponder implements InteractionResponder {
        private final List<String> events = new ArrayList<>();
        private AcknowledgementState state = AcknowledgementState.PENDING;
        private TokenState tokenState = TokenState.BEFORE_ACK;

        @Override
        public AcknowledgementState getAcknowledgementState() {
            return state;
        }

        @Override
        public AckDeadlineState getAckDeadlineState() {
            return AckDeadlineState.WITHIN_DEADLINE;
        }

        @Override
        public TokenState getTokenState() {
            return tokenState;
        }

        @Override
        public CompletionStage<Void> reply(CommandReply reply, ResponseVisibility visibility) {
            events.add("reply:" + visibility + ":" + reply.getContent());
            state = AcknowledgementState.REPLIED;
            tokenState = TokenState.ACTIVE;
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<Void> deferReply(ResponseVisibility visibility) {
            events.add("defer:" + visibility);
            state = visibility == ResponseVisibility.EPHEMERAL
                    ? AcknowledgementState.DEFERRED_EPHEMERAL
                    : AcknowledgementState.DEFERRED_PUBLIC;
            tokenState = TokenState.ACTIVE;
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<Void> editOriginal(CommandReply reply) {
            events.add("edit:" + reply.getContent());
            state = AcknowledgementState.REPLIED;
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<Void> deleteOriginal() {
            events.add("delete");
            state = AcknowledgementState.DELETED;
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletionStage<Void> sendFollowup(CommandReply reply, ResponseVisibility visibility) {
            events.add("followup:" + visibility + ":" + reply.getContent());
            return CompletableFuture.completedFuture(null);
        }
    }

    private static final class RecordingAutocompleteResponder implements AutocompleteResponder {
        private final List<CommandChoice> choices = new ArrayList<>();
        private AcknowledgementState state = AcknowledgementState.PENDING;

        @Override
        public AcknowledgementState getAcknowledgementState() {
            return state;
        }

        @Override
        public AckDeadlineState getAckDeadlineState() {
            return AckDeadlineState.WITHIN_DEADLINE;
        }

        @Override
        public CompletionStage<Void> respond(List<CommandChoice> choices) {
            this.choices.addAll(choices);
            this.state = AcknowledgementState.REPLIED;
            return CompletableFuture.completedFuture(null);
        }
    }

    private static final class UnsupportedConversionStage implements CompletionStage<Void> {
        @Override
        public CompletableFuture<Void> toCompletableFuture() {
            throw new UnsupportedOperationException("toCompletableFuture not supported");
        }

        @Override
        public <U> CompletionStage<U> thenApply(Function<? super Void, ? extends U> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> thenApplyAsync(Function<? super Void, ? extends U> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> thenApplyAsync(Function<? super Void, ? extends U> fn, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> thenAccept(Consumer<? super Void> action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> thenAcceptAsync(Consumer<? super Void> action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> thenAcceptAsync(Consumer<? super Void> action, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> thenRun(Runnable action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> thenRunAsync(Runnable action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> thenRunAsync(Runnable action, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U, V> CompletionStage<V> thenCombine(
                CompletionStage<? extends U> other, BiFunction<? super Void, ? super U, ? extends V> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U, V> CompletionStage<V> thenCombineAsync(
                CompletionStage<? extends U> other, BiFunction<? super Void, ? super U, ? extends V> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U, V> CompletionStage<V> thenCombineAsync(
                CompletionStage<? extends U> other,
                BiFunction<? super Void, ? super U, ? extends V> fn,
                Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<Void> thenAcceptBoth(
                CompletionStage<? extends U> other, BiConsumer<? super Void, ? super U> action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<Void> thenAcceptBothAsync(
                CompletionStage<? extends U> other, BiConsumer<? super Void, ? super U> action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<Void> thenAcceptBothAsync(
                CompletionStage<? extends U> other, BiConsumer<? super Void, ? super U> action, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> runAfterBoth(CompletionStage<?> other, Runnable action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> runAfterBothAsync(CompletionStage<?> other, Runnable action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> runAfterBothAsync(
                CompletionStage<?> other, Runnable action, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> applyToEither(
                CompletionStage<? extends Void> other, Function<? super Void, U> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> applyToEitherAsync(
                CompletionStage<? extends Void> other, Function<? super Void, U> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> applyToEitherAsync(
                CompletionStage<? extends Void> other, Function<? super Void, U> fn, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> acceptEither(
                CompletionStage<? extends Void> other, Consumer<? super Void> action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> acceptEitherAsync(
                CompletionStage<? extends Void> other, Consumer<? super Void> action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> acceptEitherAsync(
                CompletionStage<? extends Void> other, Consumer<? super Void> action, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> runAfterEither(CompletionStage<?> other, Runnable action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> runAfterEitherAsync(CompletionStage<?> other, Runnable action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> runAfterEitherAsync(
                CompletionStage<?> other, Runnable action, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> thenCompose(Function<? super Void, ? extends CompletionStage<U>> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> thenComposeAsync(Function<? super Void, ? extends CompletionStage<U>> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> thenComposeAsync(
                Function<? super Void, ? extends CompletionStage<U>> fn, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> handle(BiFunction<? super Void, Throwable, ? extends U> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> handleAsync(BiFunction<? super Void, Throwable, ? extends U> fn) {
            throw new UnsupportedOperationException();
        }

        @Override
        public <U> CompletionStage<U> handleAsync(
                BiFunction<? super Void, Throwable, ? extends U> fn, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> whenComplete(BiConsumer<? super Void, ? super Throwable> action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> whenCompleteAsync(BiConsumer<? super Void, ? super Throwable> action) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> whenCompleteAsync(
                BiConsumer<? super Void, ? super Throwable> action, Executor executor) {
            throw new UnsupportedOperationException();
        }

        @Override
        public CompletionStage<Void> exceptionally(Function<Throwable, ? extends Void> fn) {
            throw new UnsupportedOperationException();
        }
    }
}
