package com.minebridge.api.command;

/**
 * Lifecycle state of an interaction's initial acknowledgement and original response.
 *
 * <p>{@link AutocompleteResponder} uses only {@link #PENDING}, {@link #INITIAL_ACK_IN_FLIGHT},
 * {@link #REPLIED}, and {@link #UNCERTAIN}.
 */
public enum AcknowledgementState {

    /**
     * No initial acknowledgement has been initiated yet.
     */
    PENDING,

    /**
     * An initial acknowledgement ({@code reply} or {@code deferReply}) has been claimed
     * atomically and is currently in flight to Discord.
     */
    INITIAL_ACK_IN_FLIGHT,

    /**
     * Interaction was acknowledged with a public deferred ("thinking...") response.
     */
    DEFERRED_PUBLIC,

    /**
     * Interaction was acknowledged with an ephemeral deferred ("thinking...") response.
     */
    DEFERRED_EPHEMERAL,

    /**
     * Component interaction was acknowledged with a deferred message update, keeping the
     * original message intact for subsequent edits, deletions, or follow-ups.
     */
    DEFERRED_EDIT,

    /**
     * Component interaction was acknowledged by presenting a modal dialog (terminal state for
     * the triggering component interaction).
     */
    MODAL_SHOWN,

    /**
     * An initial or edited original response is present on Discord.
     */
    REPLIED,

    /**
     * The original response was deleted (or confirmed missing via {@code 10008} from a
     * confirmed post-ACK state).
     */
    DELETED,

    /**
     * An initial acknowledgement failed with an ambiguous transport/server outcome
     * (such as a network timeout or {@code 5xx}); Discord may or may not have processed it.
     */
    UNCERTAIN
}
