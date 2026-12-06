package com.alechilles.alecsnpcdebuginspector.compat;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.instructions.Instruction;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.npc.role.support.CombatSupport;
import com.hypixel.hytale.server.npc.role.support.EntitySupport;
import com.hypixel.hytale.server.npc.role.support.MarkedEntitySupport;
import com.hypixel.hytale.server.npc.role.support.MotionContextSupport;
import com.hypixel.hytale.server.npc.role.support.StateSupport;
import com.hypixel.hytale.server.npc.storage.AlarmStore;
import javax.annotation.Nullable;

/**
 * Null-safe reads of the NPC role supports, which are ECS components on every supported server.
 *
 * <p>The {@code role} arguments only gate the read: an NPC without a role has no supports worth showing.</p>
 */
public final class NpcDebugCompatibility {
    private NpcDebugCompatibility() {
    }

    @Nullable
    public static StateSupport stateSupport(@Nullable Role role,
                                            @Nullable Ref<EntityStore> ref,
                                            @Nullable ComponentAccessor<EntityStore> accessor) {
        return hasContext(role, ref, accessor) ? StateSupport.get(ref, accessor) : null;
    }

    @Nullable
    public static EntitySupport entitySupport(@Nullable Role role,
                                              @Nullable Ref<EntityStore> ref,
                                              @Nullable ComponentAccessor<EntityStore> accessor) {
        return hasContext(role, ref, accessor) ? EntitySupport.get(ref, accessor) : null;
    }

    @Nullable
    public static MarkedEntitySupport markedEntitySupport(@Nullable Role role,
                                                          @Nullable Ref<EntityStore> ref,
                                                          @Nullable ComponentAccessor<EntityStore> accessor) {
        return hasContext(role, ref, accessor) ? MarkedEntitySupport.get(ref, accessor) : null;
    }

    @Nullable
    public static CombatSupport combatSupport(@Nullable Role role,
                                              @Nullable Ref<EntityStore> ref,
                                              @Nullable ComponentAccessor<EntityStore> accessor) {
        return hasContext(role, ref, accessor) ? CombatSupport.get(ref, accessor) : null;
    }

    /** Returns the queued body motion step without acquiring the pooled execution support. */
    @Nullable
    public static Instruction nextBodyMotionStep(@Nullable Ref<EntityStore> ref,
                                                 @Nullable ComponentAccessor<EntityStore> accessor) {
        MotionContextSupport motion = motionContext(ref, accessor);
        return motion != null ? motion.getNextBodyMotionStep() : null;
    }

    /** Returns the queued head motion step without acquiring the pooled execution support. */
    @Nullable
    public static Instruction nextHeadMotionStep(@Nullable Ref<EntityStore> ref,
                                                 @Nullable ComponentAccessor<EntityStore> accessor) {
        MotionContextSupport motion = motionContext(ref, accessor);
        return motion != null ? motion.getNextHeadMotionStep() : null;
    }

    @Nullable
    public static AlarmStore alarmStore(@Nullable Ref<EntityStore> ref,
                                        @Nullable ComponentAccessor<EntityStore> accessor) {
        return hasComponentContext(ref, accessor) ? AlarmStore.get(ref, accessor) : null;
    }

    @Nullable
    private static MotionContextSupport motionContext(@Nullable Ref<EntityStore> ref,
                                                      @Nullable ComponentAccessor<EntityStore> accessor) {
        return hasComponentContext(ref, accessor)
                ? accessor.getComponent(ref, MotionContextSupport.getComponentType())
                : null;
    }

    private static boolean hasContext(@Nullable Role role,
                                      @Nullable Ref<EntityStore> ref,
                                      @Nullable ComponentAccessor<EntityStore> accessor) {
        return role != null && hasComponentContext(ref, accessor);
    }

    private static boolean hasComponentContext(@Nullable Ref<EntityStore> ref,
                                               @Nullable ComponentAccessor<EntityStore> accessor) {
        return ref != null && ref.isValid() && accessor != null;
    }
}
