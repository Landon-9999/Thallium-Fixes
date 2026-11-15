package me.landon9999.thalliumfixes.mixin.compat.distanthorizons;

import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkProviderServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.common.wrappers.worldGeneration.DhInternalServerGenerator", remap = false)
public abstract class DhInternalServerGeneratorMixin {
    @Redirect(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/gen/ChunkProviderServer;queueUnload(Lnet/minecraft/world/chunk/Chunk;)V",
            remap = true), remap = false, require = 1)
    private void thalliumfixes$preservePlayerChunks(ChunkProviderServer provider, Chunk chunk) {
        if (!((WorldServer) chunk.getWorld()).getPlayerChunkMap().contains(chunk.x, chunk.z)) {
            provider.queueUnload(chunk);
        }
    }
}
