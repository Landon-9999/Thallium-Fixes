package me.landon9999.thalliumfixes.mixin.server.save;

import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ChunkProviderServer.class)
public interface ChunkProviderServerAccessor {
    @Invoker("saveChunkExtraData")
    void thalliumFixes$saveChunkExtraData(Chunk chunk);

    @Invoker("saveChunkData")
    void thalliumFixes$saveChunkData(Chunk chunk);
}
