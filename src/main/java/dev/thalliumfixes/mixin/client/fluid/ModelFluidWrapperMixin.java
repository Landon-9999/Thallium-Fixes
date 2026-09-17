// SPDX-License-Identifier: LGPL-3.0-only
package dev.thalliumfixes.mixin.client.fluid;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.VertexFormat;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.model.IModelState;
import net.minecraftforge.client.model.ModelFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import dev.thalliumfixes.client.fluid.FluidBakedModel;
import dev.thalliumfixes.core.ClientFixesConfig;

import java.util.function.Function;

@Mixin(value = ModelFluid.class, remap = false)
public abstract class ModelFluidWrapperMixin {
    @Inject(method = "bake", at = @At("RETURN"), cancellable = true)
    private void thalliumfixes$wrapFluidModel(IModelState state, VertexFormat format,
            Function<ResourceLocation, TextureAtlasSprite> bakedTextureGetter,
            CallbackInfoReturnable<IBakedModel> cir) {
        IBakedModel model = cir.getReturnValue();
        if (!ClientFixesConfig.forgeFluidAllocations || !(model instanceof ModelFluidCacheAccessor)) {
            return;
        }
        ModelFluidCacheAccessor cacheAccessor = (ModelFluidCacheAccessor)model;
        cir.setReturnValue(new FluidBakedModel(model, cacheAccessor.getModelCache()));
    }
}
