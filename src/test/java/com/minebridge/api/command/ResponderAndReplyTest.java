package com.minebridge.api.command;

import com.minebridge.api.component.ActionRow;
import com.minebridge.api.component.ButtonDefinition;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResponderAndReplyTest {

    private static final String SUPPLEMENTARY_LETTER = "\uD840\uDC00"; // 1 code point, 2 UTF-16 chars

    @Test
    void commandReplyValidatesCodePointBoundsAndEquality() {
        CommandReply simple = CommandReply.text("Hello!");
        assertEquals("Hello!", simple.getContent());
        assertEquals(simple, CommandReply.builder().content("Hello!").build());
        assertEquals(simple.hashCode(), CommandReply.builder().content("Hello!").build().hashCode());
        assertNotEquals(simple, CommandReply.text("World!"));
        assertTrue(simple.toString().contains("contentLength=6"));

        String max2000 = SUPPLEMENTARY_LETTER.repeat(2000);
        assertEquals(4000, max2000.length());
        assertEquals(max2000, CommandReply.text(max2000).getContent());

        String over2001 = SUPPLEMENTARY_LETTER.repeat(2001);
        assertThrows(IllegalArgumentException.class, () -> CommandReply.text(over2001));
        assertThrows(IllegalArgumentException.class, () -> CommandReply.text(""));
        assertThrows(IllegalArgumentException.class, () -> CommandReply.text("   "));
        assertThrows(NullPointerException.class, () -> CommandReply.text(null));
    }

    @Test
    void interactionDeliveryExceptionPreservesReasonAndCause() {
        RuntimeException cause = new RuntimeException("timeout");
        InteractionDeliveryException ex = new InteractionDeliveryException(
                InteractionFailureReason.AMBIGUOUS_TRANSPORT_FAILURE,
                "Request timed out",
                cause);

        assertEquals(InteractionFailureReason.AMBIGUOUS_TRANSPORT_FAILURE, ex.getReason());
        assertEquals("Request timed out", ex.getMessage());
        assertSame(cause, ex.getCause());

        InteractionDeliveryException withoutCause = new InteractionDeliveryException(
                InteractionFailureReason.INTERACTION_EXPIRED, "Expired");
        assertEquals(InteractionFailureReason.INTERACTION_EXPIRED, withoutCause.getReason());

        assertThrows(NullPointerException.class,
                () -> new InteractionDeliveryException(null, "msg"));
    }

    @Test
    void stateAndVisibilityEnumsContainExpectedValues() {
        assertEquals(2, ResponseVisibility.values().length);
        assertEquals(9, AcknowledgementState.values().length);
        assertEquals(AcknowledgementState.DEFERRED_EDIT, AcknowledgementState.valueOf("DEFERRED_EDIT"));
        assertEquals(AcknowledgementState.MODAL_SHOWN, AcknowledgementState.valueOf("MODAL_SHOWN"));
        assertEquals(2, AckDeadlineState.values().length);
        assertEquals(4, TokenState.values().length);
        assertEquals(4, InteractionFailureReason.values().length);
    }

    @Test
    void commandReplySupportsComponentOnlyCombinedAndEnforcesMax5Rows() {
        ActionRow row = ActionRow.of(ButtonDefinition.primary("ok", "OK"));

        CommandReply componentOnly = CommandReply.builder()
                .addActionRow(row)
                .build();
        assertEquals("", componentOnly.getContent());
        assertEquals(1, componentOnly.getComponents().size());
        assertThrows(UnsupportedOperationException.class, () -> componentOnly.getComponents().add(row));

        CommandReply combined = CommandReply.builder()
                .content("Choose:")
                .addActionRow(row)
                .build();
        assertEquals("Choose:", combined.getContent());
        assertEquals(1, combined.getComponents().size());

        CommandReply fiveRows = CommandReply.builder()
                .components(List.of(row, row, row, row, row))
                .build();
        assertEquals(5, fiveRows.getComponents().size());

        assertThrows(IllegalArgumentException.class, () -> CommandReply.builder()
                .components(List.of(row, row, row, row, row, row))
                .build());
        assertThrows(IllegalArgumentException.class, () -> CommandReply.builder()
                .content("   ")
                .build());
        assertThrows(NullPointerException.class, () -> CommandReply.builder().build());
    }
}
