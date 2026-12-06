package com.alechilles.alecsnpcdebuginspector.commands;

import com.alechilles.alecsnpcdebuginspector.compat.NpcEngines;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.modules.entity.component.HeadRotation;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.UUID;
import javax.annotation.Nullable;
import org.joml.Vector3d;

/**
 * Resolves the NPC currently closest to player crosshair.
 */
public final class NpcDebugTargeting {
    private static final double MAX_DISTANCE = 8.0;
    private static final double MIN_DOT = 0.7;

    private NpcDebugTargeting() {
    }

    @Nullable
    public static Candidate findTargetNpc(Store<EntityStore> store, Ref<EntityStore> playerRef) {
        if (store == null || playerRef == null || !playerRef.isValid()) {
            return null;
        }
        TransformComponent transform = store.getComponent(playerRef, TransformComponent.getComponentType());
        if (transform == null) {
            return null;
        }

        HeadRotation headRotation = store.getComponent(playerRef, HeadRotation.getComponentType());
        Vector3d playerPos = new Vector3d(transform.getPosition());
        Vector3d forward = headRotation != null
                ? new Vector3d(headRotation.getDirection())
                : transform.getRotation().transform(new Vector3d(0.0, 0.0, 1.0));
        forward.normalize();

        BestCandidate best = new BestCandidate();
        var npcType = NpcEngines.get().npcComponentType();
        store.forEachChunk(Query.any(), (ArchetypeChunk<EntityStore> chunk, CommandBuffer<EntityStore> commandBuffer) -> {
            int size = chunk.size();
            for (int i = 0; i < size; i++) {
                UUIDComponent npcUuid = chunk.getComponent(i, UUIDComponent.getComponentType());
                TransformComponent npcTransform = chunk.getComponent(i, TransformComponent.getComponentType());
                if (npcUuid == null || npcTransform == null || chunk.getComponent(i, npcType) == null) {
                    continue;
                }
                Vector3d toNpc = new Vector3d(npcTransform.getPosition()).sub(playerPos);
                double distance = toNpc.length();
                if (distance <= 0.1 || distance > MAX_DISTANCE) {
                    continue;
                }
                Vector3d dir = new Vector3d(toNpc).normalize();
                double dot = forward.dot(dir);
                if (dot < MIN_DOT) {
                    continue;
                }
                double score = dot / distance;
                if (score > best.score) {
                    best.score = score;
                    best.ref = chunk.getReferenceTo(i);
                    best.npcUuid = npcUuid.getUuid();
                }
            }
        });

        if (best.ref == null || best.npcUuid == null) {
            return null;
        }
        return new Candidate(best.ref, best.npcUuid);
    }

    public static final class Candidate {
        public final Ref<EntityStore> ref;
        public final UUID npcUuid;

        Candidate(Ref<EntityStore> ref, UUID npcUuid) {
            this.ref = ref;
            this.npcUuid = npcUuid;
        }
    }

    private static final class BestCandidate {
        private Ref<EntityStore> ref;
        private UUID npcUuid;
        private double score = -1.0;
    }
}
