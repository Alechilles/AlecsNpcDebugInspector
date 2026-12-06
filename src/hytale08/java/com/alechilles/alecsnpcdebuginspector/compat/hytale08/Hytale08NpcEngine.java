package com.alechilles.alecsnpcdebuginspector.compat.hytale08;

import com.alechilles.alecsnpcdebuginspector.compat.NpcEngine;
import com.alechilles.alecsnpcdebuginspector.compat.NpcView;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.inventory.Inventory;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.components.NPCComponent;
import com.hypixel.hytale.server.npc.entities.NPCEntity;
import com.hypixel.hytale.server.npc.entities.PathManager;
import com.hypixel.hytale.server.npc.role.Role;
import com.hypixel.hytale.server.npc.role.RoleDebugFlags;
import com.hypixel.hytale.server.npc.role.support.EntitySupport;
import com.hypixel.hytale.server.npc.util.DamageData;
import com.hypixel.hytale.server.npc.util.expression.StdScope;
import com.hypixel.hytale.server.spawning.beacons.LegacySpawnBeaconComponent;
import com.hypixel.hytale.server.spawning.wrappers.BeaconSpawnWrapper;
import java.time.Instant;
import java.util.EnumSet;
import java.util.UUID;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.joml.Vector3d;

/**
 * Hytale 0.8: NPC state lives on {@link NPCComponent}; identity is the entity's {@link UUIDComponent}.
 * Compiled against a 0.8 server; loaded only on 0.8.
 */
public final class Hytale08NpcEngine implements NpcEngine {
    @Nonnull
    @Override
    public ComponentType<EntityStore, ? extends Component<EntityStore>> npcComponentType() {
        return NPCComponent.getComponentType();
    }

    @Nullable
    @Override
    public NpcView npc(@Nullable Ref<EntityStore> ref, @Nonnull ComponentAccessor<EntityStore> accessor) {
        if (ref == null || !ref.isValid()) {
            return null;
        }
        NPCComponent npc = accessor.getComponent(ref, NPCComponent.getComponentType());
        return npc == null ? null : new View(npc, ref, accessor);
    }

    @Nullable
    @Override
    public BeaconSpawnWrapper legacyBeaconSpawn(@Nonnull Ref<EntityStore> beaconRef,
                                                @Nonnull ComponentAccessor<EntityStore> accessor) {
        ComponentType<EntityStore, LegacySpawnBeaconComponent> type = LegacySpawnBeaconComponent.getComponentType();
        LegacySpawnBeaconComponent beacon = type == null || !beaconRef.isValid() ? null : accessor.getComponent(beaconRef, type);
        return beacon == null ? null : beacon.getSpawnWrapper();
    }

    @Nullable
    @Override
    public StdScope sensorScope(@Nullable EntitySupport entitySupport) {
        return entitySupport == null ? null : entitySupport.getSensorScope();
    }

    private record View(@Nonnull NPCComponent npc,
                        @Nonnull Ref<EntityStore> ref,
                        @Nonnull ComponentAccessor<EntityStore> accessor) implements NpcView {
        @Override
        public UUID getUuid() {
            UUIDComponent uuid = ref.isValid() ? accessor.getComponent(ref, UUIDComponent.getComponentType()) : null;
            return uuid == null ? null : uuid.getUuid();
        }

        @Override
        public Inventory getInventory() {
            // 0.8 keeps inventories in components; the engine's legacy NPCEntity still exposes them as one Inventory.
            NPCEntity legacy = legacyEntity();
            return legacy == null ? null : legacy.getInventory();
        }

        @Override
        public String getLegacyDisplayName() {
            NPCEntity legacy = legacyEntity();
            return legacy == null ? null : legacy.getLegacyDisplayName();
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
            return ref.isValid() ? npc.getRoleDebugFlags(ref, accessor) : null;
        }

        @Override
        public void setRoleDebugFlags(@Nonnull EnumSet<RoleDebugFlags> flags) {
            if (ref.isValid()) {
                npc.setRoleDebugFlags(ref, flags, accessor);
            }
        }

        @Nonnull
        @Override
        public Object state() {
            return npc;
        }

        @SuppressWarnings("removal")
        @Nullable
        private NPCEntity legacyEntity() {
            return ref.isValid() ? accessor.getComponent(ref, NPCEntity.getComponentType()) : null;
        }
    }
}
