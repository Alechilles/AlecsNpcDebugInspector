package com.alechilles.alecsnpcdebuginspector.compat.hytale07;

import com.alechilles.alecsnpcdebuginspector.compat.NpcEngine;
import com.alechilles.alecsnpcdebuginspector.compat.NpcView;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.entities.PathManager;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.npc.role.RoleDebugFlags;
import com.hypixel.hytale.server.npc.role.support.EntitySupport;
import com.hypixel.hytale.server.npc.util.DamageData;
import com.hypixel.hytale.server.npc.util.expression.StdScope;
import com.hypixel.hytale.server.spawning.beacons.LegacySpawnBeaconEntity;
import com.hypixel.hytale.server.spawning.wrappers.BeaconSpawnWrapper;
import java.time.Instant;
import java.util.EnumSet;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.joml.Vector3d;

/**
 * Hytale 0.7: NPC state lives on {@link NPCEntity}. Compiled against a 0.7 server; loaded only on 0.7.
 */
public final class Hytale07NpcEngine implements NpcEngine {
    @Nonnull
    @Override
    public ComponentType<EntityStore, ? extends Component<EntityStore>> npcComponentType() {
        return NPCEntity.getComponentType();
    }

    @Nullable
    @Override
    public NpcView npc(@Nullable Ref<EntityStore> ref, @Nonnull ComponentAccessor<EntityStore> accessor) {
        if (ref == null || !ref.isValid()) {
            return null;
        }
        NPCEntity npc = accessor.getComponent(ref, NPCEntity.getComponentType());
        return npc == null ? null : new View(npc);
    }

    @Nullable
    @Override
    public BeaconSpawnWrapper legacyBeaconSpawn(@Nonnull Ref<EntityStore> beaconRef,
                                                @Nonnull ComponentAccessor<EntityStore> accessor) {
        ComponentType<EntityStore, LegacySpawnBeaconEntity> type = LegacySpawnBeaconEntity.getComponentType();
        LegacySpawnBeaconEntity beacon = type == null || !beaconRef.isValid() ? null : accessor.getComponent(beaconRef, type);
        return beacon == null ? null : beacon.getSpawnWrapper();
    }

    @Nullable
    @Override
    public StdScope sensorScope(@Nullable EntitySupport entitySupport) {
        return entitySupport == null ? null : entitySupport.getSensorScope();
    }

    private record View(@Nonnull NPCEntity npc) implements NpcView {
        @Override
        public UUID getUuid() {
            return npc.getUuid();
        }

        @Override
        public Inventory getInventory() {
            return npc.getInventory();
        }

        @Override
        public String getLegacyDisplayName() {
            return npc.getLegacyDisplayName();
        }

        @Override
        public Role getRole() {
            return npc.getRole();
        }

        @Override
        public String getRoleName() {
            return npc.getRoleName();
        }

        @Override
        public int getRoleIndex() {
            return npc.getRoleIndex();
        }

        @Override
        public String getNPCTypeId() {
            return npc.getNPCTypeId();
        }

        @Override
        public Vector3d getLeashPoint() {
            return npc.getLeashPoint();
        }

        @Override
        public boolean requiresLeashPosition() {
            return npc.requiresLeashPosition();
        }

        @Override
        public Instant getSpawnInstant() {
            return npc.getSpawnInstant();
        }

        @Override
        public int getSpawnConfiguration() {
            return npc.getSpawnConfiguration();
        }

        @Override
        public boolean isDespawning() {
            return npc.isDespawning();
        }

        @Override
        public boolean isPlayingDespawnAnim() {
            return npc.isPlayingDespawnAnim();
        }

        @Override
        public double getDespawnTime() {
            return npc.getDespawnTime();
        }

        @Override
        public DamageData getDamageData() {
            return npc.getDamageData();
        }

        @Override
        public PathManager getPathManager() {
            return npc.getPathManager();
        }

        @Override
        public int getLegacyWorldgenId() {
            return npc.getLegacyWorldgenId();
        }

        @Override
        public boolean isReserved() {
            return npc.isReserved();
        }

        @Override
        public EnumSet<RoleDebugFlags> getRoleDebugFlags() {
            return npc.getRoleDebugFlags();
        }

        @Override
        public void setRoleDebugFlags(@Nonnull EnumSet<RoleDebugFlags> flags) {
            npc.setRoleDebugFlags(flags);
        }

        @Nonnull
        @Override
        public Object state() {
            return npc;
        }
    }
}
