package com.alechilles.alecsnpcdebuginspector.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

/**
 * Guards the engine seam: the build must ship an adapter that loads on the server the tests run against,
 * and the selection must pick it. A missing or wrong adapter makes every NPC read fail at runtime.
 */
class NpcEnginesTest {
    @Test
    void loadsTheAdapterForTheRunningServer() {
        boolean update8;
        try {
            Class.forName(NpcEngines.UPDATE_8_MARKER, false, getClass().getClassLoader());
            update8 = true;
        } catch (ClassNotFoundException exception) {
            update8 = false;
        }

        NpcEngine engine = NpcEngines.get();

        assertEquals(update8 ? NpcEngines.HYTALE_08_ENGINE : NpcEngines.HYTALE_07_ENGINE, engine.getClass().getName());
        assertNull(engine.npc(null, null));
        assertNull(engine.sensorScope(null));
    }
}
