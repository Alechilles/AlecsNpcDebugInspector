package com.alechilles.alecsnpcdebuginspector.runtime;

import com.alechilles.alecsnpcdebuginspector.compat.NpcDebugCompatibility;
import com.hypixel.hytale.assetstore.map.AssetMapWithIndexes;
import com.hypixel.hytale.math.util.ChunkUtil;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.RotationTuple;
import com.hypixel.hytale.server.core.universe.world.SetBlockSettings;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.chunk.WorldChunk;
import com.hypixel.hytale.server.core.util.FillerBlockUtil;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Applies harness-owned block fixtures and keeps enough state to reset them during cleanup.
 */
final class NpcRuntimeBlockFixtureMutator {
    @Nonnull
    PreparedMutation prepare(@Nonnull World world,
                             @Nonnull String requestId,
                             int tick,
                             @Nonnull NpcRuntimeFixtureSpec fixture) {
        if (fixture.kind() != NpcRuntimeFixtureKind.BLOCK) {
            throw new IllegalArgumentException("fixture is not a block fixture: " + fixture.fixtureId());
        }
        if (fixture.blockId() == null || fixture.blockId().isBlank()) {
            throw new IllegalArgumentException("block fixture requires blockId");
        }
        int worldX = blockCoordinate(fixture.position(), 0, "position");
        int worldY = blockCoordinate(fixture.position(), 1, "position");
        int worldZ = blockCoordinate(fixture.position(), 2, "position");
        int localX = localBlockCoordinate(worldX);
        int localZ = localBlockCoordinate(worldZ);
        long chunkIndex = ChunkUtil.indexChunkFromBlock(worldX, worldZ);
        String stateKey = stateKey(fixture.state());
        String appliedBlockId = appliedBlockId(fixture.blockId(), stateKey);

        if (!isChunkResident(world, chunkIndex)) {
            throw new IllegalStateException("block fixture chunk is not resident: " + chunkIndex);
        }

        int previousBlockId = NpcDebugCompatibility.isUpdate6()
                ? NpcRuntimeBlockSectionFixtureMutator.getBlock(world, worldX, worldY, worldZ)
                : LegacyChunkBlocks.getBlock(world, chunkIndex, localX, worldY, localZ);
        return new PreparedMutation(
                requestId,
                tick,
                fixture,
                worldX,
                worldY,
                worldZ,
                localX,
                localZ,
                chunkIndex,
                previousBlockId,
                appliedBlockId,
                stateKey
        );
    }

    boolean reset(@Nonnull World world, @Nonnull AppliedMutation mutation) {
        return isChunkResident(world, mutation.chunkIndex()) && setBlock(world, mutation.chunkIndex(),
                mutation.worldX(), mutation.worldY(), mutation.worldZ(),
                mutation.localX(), mutation.localZ(), mutation.previousBlockId());
    }

    static int localBlockCoordinate(int worldCoordinate) {
        return Math.floorMod(worldCoordinate, 32);
    }

    private static int blockCoordinate(@Nonnull List<Object> position, int index, @Nonnull String fieldName) {
        if (position.size() != 3) {
            throw new IllegalArgumentException(fieldName + " must contain exactly 3 coordinates");
        }
        Object value = position.get(index);
        if (value instanceof Number number) {
            return (int) Math.floor(number.doubleValue());
        }
        throw new IllegalArgumentException(fieldName + " must contain numeric coordinates");
    }

    record PreparedMutation(@Nonnull String requestId,
                            int tick,
                            @Nonnull NpcRuntimeFixtureSpec fixture,
                            int worldX,
                            int worldY,
                            int worldZ,
                            int localX,
                            int localZ,
                            long chunkIndex,
                            int previousBlockId,
                            @Nonnull String appliedBlockId,
                            @Nullable String stateKey) {
        @Nonnull
        NpcRuntimeTraceRecord beforeApplyRecord() {
            return baseRecord("before-apply", "pending", null)
                    .with("previousBlockId", previousBlockId);
        }

        @Nonnull
        AppliedMutation apply(@Nonnull World world) {
            if (!isChunkResident(world, chunkIndex)) {
                throw new IllegalStateException("block fixture chunk became unavailable: " + chunkIndex);
            }
            int blockId = BlockType.getAssetMap().getIndex(appliedBlockId);
            if (blockId == AssetMapWithIndexes.NOT_FOUND) {
                throw new IllegalArgumentException("Unknown key! " + appliedBlockId);
            }
            boolean applied = setBlock(world, chunkIndex, worldX, worldY, worldZ, localX, localZ, blockId);
            if (!applied) {
                throw new IllegalStateException("block fixture setBlock returned false");
            }
            return new AppliedMutation(
                    requestId,
                    tick,
                    fixture.fixtureId(),
                    fixture.blockId(),
                    appliedBlockId,
                    fixture.state(),
                    stateKey,
                    worldX,
                    worldY,
                    worldZ,
                    localX,
                    localZ,
                    chunkIndex,
                    previousBlockId
            );
        }

        @Nonnull
        private NpcRuntimeTraceRecord baseRecord(@Nonnull String phase,
                                                 @Nonnull String status,
                                                 @Nullable String error) {
            NpcRuntimeTraceRecord record = NpcRuntimeTraceRecord.of(requestId, tick, "block-fixture-mutation")
                    .with("fixtureId", fixture.fixtureId())
                    .with("phase", phase)
                    .with("status", status)
                    .with("blockId", fixture.blockId())
                    .with("appliedBlockId", appliedBlockId)
                    .with("state", fixture.state())
                    .with("stateKey", stateKey)
                    .with("position", fixture.position())
                    .with("worldPosition", List.of(worldX, worldY, worldZ))
                    .with("localPosition", List.of(localX, worldY, localZ))
                    .with("chunkIndex", chunkIndex)
                    .with("unsupportedFields", List.of());
            if (error != null) {
                record.with("error", error);
            }
            return record;
        }
    }

    /** True when the chunk is in memory, ticking or not, as the removed World#getChunkIf* lookups checked. */
    private static boolean isChunkResident(@Nonnull World world, long chunkIndex) {
        return world.getChunkStore().getChunkReference(chunkIndex) != null;
    }

    private static boolean setBlock(@Nonnull World world, long chunkIndex,
                                    int worldX, int worldY, int worldZ,
                                    int localX, int localZ, int blockId) {
        BlockType blockType = blockId == BlockType.EMPTY_ID
                ? BlockType.EMPTY
                : BlockType.getAssetMap().getAsset(blockId);
        if (blockType == null) {
            return false;
        }
        if (NpcDebugCompatibility.isUpdate6()) {
            return NpcRuntimeBlockSectionFixtureMutator.setBlock(
                    world, worldX, worldY, worldZ, blockId, blockType);
        }
        return LegacyChunkBlocks.setBlock(world, chunkIndex, localX, worldY, localZ, blockId, blockType);
    }

    /**
     * Update 5 block access through WorldChunk, which Update 7 (0.7.2) no longer has. The methods are bound by
     * name on first use, so Update 6 and later servers never resolve them.
     */
    private static final class LegacyChunkBlocks {
        private static final MethodHandle GET_BLOCK = bind("getBlock",
                MethodType.methodType(int.class, int.class, int.class, int.class));
        private static final MethodHandle SET_BLOCK = bind("setBlock",
                MethodType.methodType(boolean.class, int.class, int.class, int.class, int.class,
                        BlockType.class, int.class, int.class, int.class));

        private LegacyChunkBlocks() {
        }

        static int getBlock(@Nonnull World world, long chunkIndex, int localX, int y, int localZ) {
            WorldChunk chunk = chunk(world, chunkIndex);
            if (chunk == null) {
                throw new IllegalStateException("block fixture chunk is not resident: " + chunkIndex);
            }
            try {
                return (int) GET_BLOCK.invokeExact(chunk, localX, y, localZ);
            } catch (Throwable throwable) {
                throw new IllegalStateException("block fixture getBlock failed", throwable);
            }
        }

        static boolean setBlock(@Nonnull World world, long chunkIndex, int localX, int y, int localZ,
                                int blockId, @Nonnull BlockType blockType) {
            WorldChunk chunk = chunk(world, chunkIndex);
            if (chunk == null) {
                return false;
            }
            try {
                return (boolean) SET_BLOCK.invokeExact(chunk, localX, y, localZ, blockId, blockType,
                        RotationTuple.NONE_INDEX, FillerBlockUtil.NO_FILLER, SetBlockSettings.NONE);
            } catch (Throwable throwable) {
                throw new IllegalStateException("block fixture setBlock failed", throwable);
            }
        }

        @Nullable
        private static WorldChunk chunk(@Nonnull World world, long chunkIndex) {
            return world.getChunkStore().getChunkComponent(chunkIndex, WorldChunk.getComponentType());
        }

        @Nonnull
        private static MethodHandle bind(@Nonnull String name, @Nonnull MethodType type) {
            try {
                return MethodHandles.publicLookup().findVirtual(WorldChunk.class, name, type);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("WorldChunk#" + name + " is unavailable on this server", exception);
            }
        }
    }

    record AppliedMutation(@Nonnull String requestId,
                           int tick,
                           @Nonnull String fixtureId,
                           @Nonnull String blockId,
                           @Nonnull String appliedBlockId,
                           @Nullable Object state,
                           @Nullable String stateKey,
                           int worldX,
                           int worldY,
                           int worldZ,
                           int localX,
                           int localZ,
                           long chunkIndex,
                           int previousBlockId) {
        @Nonnull
        NpcRuntimeTraceRecord appliedRecord() {
            return NpcRuntimeTraceRecord.of(requestId, tick, "block-fixture-mutation")
                    .with("fixtureId", fixtureId)
                    .with("phase", "after-apply")
                    .with("status", "applied")
                    .with("blockId", blockId)
                    .with("appliedBlockId", appliedBlockId)
                    .with("state", state)
                    .with("stateKey", stateKey)
                    .with("worldPosition", List.of(worldX, worldY, worldZ))
                    .with("localPosition", List.of(localX, worldY, localZ))
                    .with("chunkIndex", chunkIndex)
                    .with("previousBlockId", previousBlockId)
                    .with("unsupportedFields", List.of());
        }

        @Nonnull
        Map<String, Object> toMap() {
            LinkedHashMap<String, Object> map = new LinkedHashMap<>();
            map.put("fixtureId", fixtureId);
            map.put("blockId", blockId);
            map.put("appliedBlockId", appliedBlockId);
            if (state != null) {
                map.put("state", state);
            }
            if (stateKey != null) {
                map.put("stateKey", stateKey);
            }
            map.put("worldPosition", List.of(worldX, worldY, worldZ));
            map.put("localPosition", List.of(localX, worldY, localZ));
            map.put("chunkIndex", chunkIndex);
            map.put("previousBlockId", previousBlockId);
            return map;
        }
    }

    @Nullable
    private static String stateKey(@Nullable Object state) {
        if (state == null) {
            return null;
        }
        if (state instanceof String text) {
            if (text.isBlank()) {
                throw new IllegalArgumentException("block fixture state must not be blank");
            }
            return text;
        }
        if (state instanceof Map<?, ?> map) {
            for (String key : List.of("stateKey", "key", "state", "id")) {
                Object value = map.get(key);
                if (value instanceof String text && !text.isBlank()) {
                    return text;
                }
            }
            if (map.size() == 1) {
                Object value = map.values().iterator().next();
                if (value instanceof String text && !text.isBlank()) {
                    return text;
                }
            }
            throw new IllegalArgumentException("block fixture state object must provide stateKey, key, state, id, or one string value");
        }
        throw new IllegalArgumentException("block fixture state must be a string or object");
    }

    @Nonnull
    private static String appliedBlockId(@Nonnull String blockId, @Nullable String stateKey) {
        if (stateKey == null) {
            return blockId;
        }
        BlockType blockType = BlockType.fromString(blockId);
        String resolved = blockType.getBlockKeyForState(stateKey);
        if (resolved == null || resolved.isBlank()) {
            throw new IllegalArgumentException("block fixture state key is not valid for blockId " + blockId + ": " + stateKey);
        }
        return resolved;
    }
}
