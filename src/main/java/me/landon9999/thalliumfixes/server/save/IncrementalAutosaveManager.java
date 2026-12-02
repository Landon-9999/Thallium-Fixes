package me.landon9999.thalliumfixes.server.save;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import me.landon9999.thalliumfixes.mixin.server.save.ChunkProviderServerAccessor;
import me.landon9999.thalliumfixes.mixin.server.save.WorldServerAccessor;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerChunkMap;
import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class IncrementalAutosaveManager {
    private static final Logger LOGGER = LogManager.getLogger("Thallium Fixes");
    private final Deque<WorldBatch> batches = new ArrayDeque<>();
    private final AsyncSavedDataWriter savedDataWriter = new AsyncSavedDataWriter();

    public void begin(MinecraftServer server) {
        if (!this.batches.isEmpty()) {
            return;
        }

        for (WorldServer world : server.worlds) {
            if (world == null) {
                continue;
            }

            ChunkProviderServer provider = world.getChunkProvider();
            if (provider.canSave()) {
                this.batches.addLast(new WorldBatch(world, provider));
            }
        }
    }

    public void tick(MinecraftServer server, int chunkBudget) {
        this.savedDataWriter.processFailures();
        if (chunkBudget <= 0 || this.batches.isEmpty()) {
            return;
        }

        server.profiler.startSection("thalliumFixesIncrementalAutosave");

        try {
            int chunksSaved = 0;

            while (chunksSaved < chunkBudget && !this.batches.isEmpty()) {
                WorldBatch batch = this.batches.peekFirst();
                chunksSaved += batch.process(chunkBudget - chunksSaved, this.savedDataWriter);

                if (batch.isComplete()) {
                    this.batches.removeFirst();
                } else {
                    break;
                }
            }
        } finally {
            server.profiler.endSection();
        }
    }

    public void clear() {
        this.batches.clear();
        this.savedDataWriter.flush();
    }

    public void close() {
        this.batches.clear();
        this.savedDataWriter.close();
    }

    private static final class WorldBatch {
        private final WorldServer world;
        private final ChunkProviderServer provider;
        private final List<Chunk> chunks;
        private int index;
        private boolean started;
        private boolean complete;

        private WorldBatch(WorldServer world, ChunkProviderServer provider) {
            this.world = world;
            this.provider = provider;
            this.chunks = new ArrayList<>(provider.getLoadedChunks());
        }

        private int process(int chunkBudget, AsyncSavedDataWriter savedDataWriter) {
            if (!this.started) {
                this.started = true;

                if (!this.provider.canSave()) {
                    this.complete = true;
                    return 0;
                }

                AsyncSavedDataWriter previousWriter = AsyncSavedDataWriter.current();
                AsyncSavedDataWriter.setCurrent(savedDataWriter);
                try {
                    ((WorldServerAccessor) this.world).thalliumFixes$saveLevel();
                } catch (MinecraftException e) {
                    LOGGER.warn(e.getMessage());
                    this.complete = true;
                    return 0;
                } finally {
                    AsyncSavedDataWriter.setCurrent(previousWriter);
                }
            }

            ChunkProviderServerAccessor accessor = (ChunkProviderServerAccessor) this.provider;
            int chunksSaved = 0;

            while (this.index < this.chunks.size() && chunksSaved < chunkBudget) {
                Chunk chunk = this.chunks.get(this.index++);
                if (this.provider.getLoadedChunk(chunk.x, chunk.z) != chunk) {
                    continue;
                }

                accessor.thalliumFixes$saveChunkExtraData(chunk);

                if (chunk.needsSaving(true)) {
                    accessor.thalliumFixes$saveChunkData(chunk);
                    chunk.setModified(false);
                    chunksSaved++;
                }
            }

            if (this.index >= this.chunks.size()) {
                this.finish();
            }

            return chunksSaved;
        }

        private void finish() {
            MinecraftForge.EVENT_BUS.post(new WorldEvent.Save(this.world));
            PlayerChunkMap playerChunkMap = this.world.getPlayerChunkMap();

            for (Chunk chunk : this.chunks) {
                if (this.provider.getLoadedChunk(chunk.x, chunk.z) == chunk
                        && !playerChunkMap.contains(chunk.x, chunk.z)) {
                    this.provider.queueUnload(chunk);
                }
            }

            this.complete = true;
        }

        private boolean isComplete() {
            return this.complete;
        }
    }
}
