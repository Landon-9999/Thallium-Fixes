package me.landon9999.thalliumfixes.server.save;

import net.minecraft.command.CommandException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.storage.IChunkLoader;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = "thalliumfixes")
public final class SaveEvents {
    private SaveEvents() {
    }

    private static ChunkSaveQueue queue(WorldServer world) {
        IChunkLoader loader = world.getChunkProvider().chunkLoader;
        return loader instanceof ChunkSaveQueue.Owner ? ((ChunkSaveQueue.Owner) loader).thalliumFixes$chunkSaves() : null;
    }

    @SubscribeEvent
    public static void onSave(WorldEvent.Save event) {
        if (!(event.getWorld() instanceof WorldServer)) return;
        WorldServer world = (WorldServer) event.getWorld();
        ChunkSaveQueue queue = queue(world);
        if (queue != null && world.getChunkProvider().canSave()) queue.retryFailed();
    }

    @SubscribeEvent
    public static void onUnload(WorldEvent.Unload event) {
        if (!(event.getWorld() instanceof WorldServer)) return;
        WorldServer world = (WorldServer) event.getWorld();
        MinecraftServer server = world.getMinecraftServer();
        if (!(server instanceof AsyncSavedDataWriter.Owner)) return;
        ((AsyncSavedDataWriter.Owner) server).thalliumFixes$savedDataWriter().flush();
        ChunkSaveQueue queue = queue(world);
        if (queue != null) queue.flush();
    }

    public static void checkSaves(MinecraftServer server, boolean drain) throws CommandException {
        if (drain) ((AsyncSavedDataWriter.Owner) server).thalliumFixes$savedDataWriter().flush();
        int failures = 0;
        for (WorldServer world : server.worlds) {
            if (world == null) continue;
            ChunkSaveQueue queue = queue(world);
            if (queue == null) continue;
            if (drain) queue.flush();
            failures += queue.failureCount();
        }
        if (failures != 0) throw new CommandException("commands.save.failed", failures + " chunk writes failed; see server log");
    }
}
