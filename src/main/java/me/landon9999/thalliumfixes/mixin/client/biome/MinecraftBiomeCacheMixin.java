// SPDX-License-Identifier: GPL-3.0-only
package me.landon9999.thalliumfixes.mixin.client.biome;

import me.landon9999.thalliumfixes.client.biome.BiomeIdCache;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftBiomeCacheMixin {
    @Inject(method = "loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V", at = @At("HEAD"))
    private void thalliumfixes$clearBiomeCache(WorldClient world, String message, CallbackInfo ci) {
        BiomeIdCache.clear();
    }
}
