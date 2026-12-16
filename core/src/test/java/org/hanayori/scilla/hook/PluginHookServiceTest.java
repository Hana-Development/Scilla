package org.hanayori.scilla.hook;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNull;

class PluginHookServiceTest {

    @Test
    void loadsAndReflectsWithoutSoftDependApisOnClasspath() {
        PluginHookService service = assertDoesNotThrow(PluginHookService::new);
        assertDoesNotThrow(() -> service.getClass().getDeclaredFields());
        assertNull(service.getSvcHook());
    }
}
