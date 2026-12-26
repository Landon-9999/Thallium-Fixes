package me.landon9999.thalliumfixes.mixin.compat.distanthorizons;

import com.seibel.distanthorizons.core.pos.DhChunkPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = DhChunkPos.class, remap = false)
public abstract class DhChunkPosMixin {
    @Shadow protected int x;
    @Shadow protected int z;

    @Overwrite
    public int hashCode() {
        return 31 * (31 + x) + z;
    }
}
