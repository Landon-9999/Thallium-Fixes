// SPDX-License-Identifier: GPL-3.0-only
package me.landon9999.thalliumfixes.client.fluid;

import com.google.common.cache.LoadingCache;
import me.landon9999.thalliumfixes.core.Fix;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.client.model.BakedModelWrapper;

import javax.annotation.Nullable;
import java.util.List;

public final class FluidBakedModel extends BakedModelWrapper<IBakedModel> {
    private final LoadingCache<Long, IBakedModel> modelCache;

    public FluidBakedModel(IBakedModel originalModel, LoadingCache<Long, IBakedModel> modelCache) {
        super(originalModel);
        this.modelCache = modelCache;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable IBlockState state, @Nullable EnumFacing side, long rand) {
        if (!Fix.FORGE_FLUID_ALLOCATIONS.enabled() || side == null || !(state instanceof FluidExtendedBlockState)) {
            return super.getQuads(state, side, rand);
        }

        FluidExtendedBlockState fluidState = (FluidExtendedBlockState)state;
        Object cachedModel = fluidState.getCachedFluidModel(this);
        if (cachedModel == null) {
            cachedModel = this.modelCache.getUnchecked(fluidState.getFluidModelKey());
            fluidState.setCachedFluidModel(this, cachedModel);
        }
        return ((IBakedModel)cachedModel).getQuads(state, side, rand);
    }
}
