package com.alechilles.alecsnpcdebuginspector.compat;

import javax.annotation.Nonnull;

/**
 * Picks the {@link NpcEngine} for the running server once, on first use.
 *
 * <p>Both implementations ship in the jar, but only the one for the running engine is ever loaded:
 * the other refers to classes and members that do not exist on this server.</p>
 */
public final class NpcEngines {
    static final String UPDATE_8_MARKER = "com.hypixel.hytale.server.npc.components.NPCComponent";
    static final String HYTALE_07_ENGINE = "com.alechilles.alecsnpcdebuginspector.compat.hytale07.Hytale07NpcEngine";
    static final String HYTALE_08_ENGINE = "com.alechilles.alecsnpcdebuginspector.compat.hytale08.Hytale08NpcEngine";

    private NpcEngines() {
    }

    @Nonnull
    public static NpcEngine get() {
        return Holder.ENGINE;
    }

    /** Returns the engine class name for the running server. */
    @Nonnull
    static String engineClassName(@Nonnull ClassLoader loader) {
        try {
            Class.forName(UPDATE_8_MARKER, false, loader);
            return HYTALE_08_ENGINE;
        } catch (ClassNotFoundException | LinkageError ignored) {
            return HYTALE_07_ENGINE;
        }
    }

    private static final class Holder {
        private static final NpcEngine ENGINE = load();

        private static NpcEngine load() {
            ClassLoader loader = NpcEngines.class.getClassLoader();
            String className = engineClassName(loader);
            try {
                return (NpcEngine) Class.forName(className, true, loader).getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException | LinkageError exception) {
                throw new IllegalStateException("NPC Inspector engine adapter is unavailable: " + className, exception);
            }
        }
    }
}
