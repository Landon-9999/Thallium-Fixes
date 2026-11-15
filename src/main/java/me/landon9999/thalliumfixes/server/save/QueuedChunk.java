package me.landon9999.thalliumfixes.server.save;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.ChunkPos;

public final class QueuedChunk {
    public final ChunkPos pos;
    public final NBTTagCompound compound;

    public QueuedChunk(ChunkPos pos, NBTTagCompound compound) {
        this.pos = pos;
        this.compound = compound;
    }
}
