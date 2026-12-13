package com.minebridge.api.discord;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscordApiContractTest {

    @Test
    void operationResultFactoriesSetExpectedStatusAndDetail() {
        DiscordOperationResult ok = DiscordOperationResult.success();
        assertTrue(ok.isSuccess());
        assertEquals(DiscordOperationStatus.SUCCESS, ok.status());
        assertNull(ok.detail());

        DiscordOperationResult blocked = DiscordOperationResult.blocked("DMs disabled");
        assertFalse(blocked.isSuccess());
        assertEquals(DiscordOperationStatus.BLOCKED, blocked.status());
        assertEquals("DMs disabled", blocked.detail());

        assertEquals(DiscordOperationStatus.UNAVAILABLE,
                DiscordOperationResult.unavailable("offline").status());
        assertEquals(DiscordOperationStatus.NOT_FOUND,
                DiscordOperationResult.notFound("missing").status());
        assertEquals(DiscordOperationStatus.PERMISSION_DENIED,
                DiscordOperationResult.permissionDenied("hierarchy").status());
        assertEquals(DiscordOperationStatus.RATE_LIMITED,
                DiscordOperationResult.rateLimited("429").status());
        assertEquals(DiscordOperationStatus.FAILED,
                DiscordOperationResult.failed("timeout").status());

        assertThrows(NullPointerException.class, () -> new DiscordOperationResult(null, "bad"));
    }

    @Test
    void guildBanAndUnbanEventsValidateTimestamp() {
        Instant now = Instant.now();
        DiscordGuildBanEvent ban = new DiscordGuildBanEvent(123L, 456L, now);
        assertEquals(123L, ban.guildId());
        assertEquals(456L, ban.userId());
        assertEquals(now, ban.occurredAt());

        DiscordGuildUnbanEvent unban = new DiscordGuildUnbanEvent(123L, 456L, now);
        assertEquals(123L, unban.guildId());
        assertEquals(456L, unban.userId());
        assertEquals(now, unban.occurredAt());

        assertThrows(NullPointerException.class, () -> new DiscordGuildBanEvent(1L, 2L, null));
        assertThrows(NullPointerException.class, () -> new DiscordGuildUnbanEvent(1L, 2L, null));
    }
}
