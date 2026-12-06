package com.alechilles.alecsnpcdebuginspector.compat;

import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.npc.entities.PathManager;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.npc.role.RoleDebugFlags;
import com.hypixel.hytale.server.npc.util.DamageData;
import java.time.Instant;
import java.util.EnumSet;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.joml.Vector3d;

/**
 * Read access to one loaded NPC, independent of where the running server keeps NPC state.
 *
 * <p>Hytale 0.7 keeps it on {@code NPCEntity}; 0.8 moved it to {@code NPCComponent}. Get a view from
 * {@link NpcEngines#get()} and use it only on the world thread that owns the NPC's store, during the
 * call that obtained it.</p>
 */
public interface NpcView {
    @Nullable
    UUID getUuid();

    @Nullable
    Inventory getInventory();

    @Nullable
    String getLegacyDisplayName();

    @Nullable
    Role getRole();

    @Nullable
    String getRoleName();

    int getRoleIndex();

    @Nullable
    String getNPCTypeId();

    @Nullable
    Vector3d getLeashPoint();

    boolean requiresLeashPosition();

    @Nullable
    Instant getSpawnInstant();

    int getSpawnConfiguration();

    boolean isDespawning();

    boolean isPlayingDespawnAnim();

    double getDespawnTime();

    @Nullable
    DamageData getDamageData();

    @Nullable
    PathManager getPathManager();

    int getLegacyWorldgenId();

    boolean isReserved();

    @Nullable
    EnumSet<RoleDebugFlags> getRoleDebugFlags();

    void setRoleDebugFlags(@Nonnull EnumSet<RoleDebugFlags> flags);

    /** The engine object that holds this NPC's state, for best-effort reflective reads of private fields. */
    @Nonnull
    Object state();
}
