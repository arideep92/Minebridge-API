package com.minebridge.api.extension;

import com.minebridge.api.ApiVersion;
import com.minebridge.api.IntegrationMode;
import com.minebridge.api.MineBridgeAPI;
import com.minebridge.api.extension.ExtensionLifecycleService.LifecycleState;
import com.minebridge.api.extension.ExtensionLifecycleService.ReloadResult;
import com.minebridge.api.extension.ExtensionLifecycleService.ReloadStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExtensionLifecycleServiceTest {

    @Test
    void defaultGetExtensionLifecycleServiceThrowsUnsupportedForOlderImplementations() {
        MineBridgeAPI legacy = new MineBridgeAPI() {
            @Override public ApiVersion getApiVersion() { return new ApiVersion(1, 2, 0); }
            @Override public String getCoreVersion() { return "1.6.0"; }
            @Override public IntegrationMode getIntegrationMode() { return IntegrationMode.BOT; }
        };
        assertThrows(UnsupportedOperationException.class, legacy::getExtensionLifecycleService);
    }

    @Test
    void reloadResultValidatesFieldsAndReportsSuccessOnlyForSuccessStatus() {
        ReloadResult ok = new ReloadResult(ReloadStatus.SUCCESS, "linkedplayer", "Reloaded");
        assertTrue(ok.isSuccess());
        assertEquals("linkedplayer", ok.extensionId());
        assertEquals("Reloaded", ok.message());

        for (ReloadStatus nonSuccess : ReloadStatus.values()) {
            if (nonSuccess == ReloadStatus.SUCCESS) {
                continue;
            }
            ReloadResult fail = new ReloadResult(nonSuccess, "linkedplayer", "Denied");
            assertFalse(fail.isSuccess());
        }

        assertThrows(NullPointerException.class, () -> new ReloadResult(null, "a", "b"));
        assertThrows(NullPointerException.class, () -> new ReloadResult(ReloadStatus.FAILED, null, "b"));
        assertThrows(NullPointerException.class, () -> new ReloadResult(ReloadStatus.FAILED, "a", null));
        assertEquals(LifecycleState.DISABLED, LifecycleState.valueOf("DISABLED"));
    }
}
