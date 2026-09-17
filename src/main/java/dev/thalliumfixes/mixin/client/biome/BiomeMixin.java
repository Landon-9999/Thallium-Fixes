// SPDX-License-Identifier: LGPL-3.0-only
package dev.thalliumfixes.mixin.client.biome;

import net.minecraft.world.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.thalliumfixes.core.ClientFixesConfig;
import dev.thalliumfixes.client.biome.BiomeIdCache;

@Mixin(Biome.class)
public class BiomeMixin {
    @Inject(method = "getBiomeForId", at = @At("HEAD"), cancellable = true)
    private static void thalliumfixes$getCachedBiome(int id, CallbackInfoReturnable<Biome> cir) {
        if (!ClientFixesConfig.biomeIdCache) {
            return;
        }

        Biome biome = BiomeIdCache.get(id);
        if (biome != null) {
            cir.setReturnValue(biome);
        }
    }

    @Inject(method = "getBiomeForId", at = @At("RETURN"))
    private static void thalliumfixes$cacheBiome(int id, CallbackInfoReturnable<Biome> cir) {
        if (!ClientFixesConfig.biomeIdCache) {
            return;
        }

        BiomeIdCache.put(id, cir.getReturnValue());
    }
}
