package me.landon9999.thalliumfixes.mixin.server.save;

import net.minecraft.world.MinecraftException;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(WorldServer.class)
public interface WorldServerAccessor {
    @Invoker("saveLevel")
    void thalliumFixes$saveLevel() throws MinecraftException;
}
