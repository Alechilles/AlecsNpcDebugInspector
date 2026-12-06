package com.alechilles.alecsnpcdebuginspector.compat;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.role.support.EntitySupport;
import com.hypixel.hytale.server.npc.util.expression.StdScope;
import com.hypixel.hytale.server.spawning.wrappers.BeaconSpawnWrapper;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Engine reads whose classes or signatures differ between Hytale 0.7 and 0.8.
 *
 * <p>One implementation per engine lives in its own source set and is compiled against that engine's
 * server. {@link NpcEngines} loads the one that matches the running server.</p>
 */
public interface NpcEngine {
    /** The component every NPC carries, for archetype scans. */
    @Nonnull
    ComponentType<EntityStore, ? extends Component<EntityStore>> npcComponentType();

    /** Returns a view of the NPC at {@code ref}, or null when the ref is invalid or not an NPC. */
    @Nullable
    NpcView npc(@Nullable Ref<EntityStore> ref, @Nonnull ComponentAccessor<EntityStore> accessor);

    /** Returns the spawn wrapper of the legacy spawn beacon at {@code beaconRef}, or null. */
    @Nullable
    BeaconSpawnWrapper legacyBeaconSpawn(@Nonnull Ref<EntityStore> beaconRef,
                                         @Nonnull ComponentAccessor<EntityStore> accessor);

    /** Returns the sensor expression scope of an NPC's entity support, or null. */
    @Nullable
    StdScope sensorScope(@Nullable EntitySupport entitySupport);
}
