// SPDX-License-Identifier: GPL-3.0-only
package me.landon9999.thalliumfixes.client.fluid;

import com.google.common.collect.ImmutableMap;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;

import java.util.Optional;

public abstract class FluidStateAccess extends ExtendedBlockState {
    private FluidStateAccess(Block block) {
        super(block, new IProperty<?>[0], new IUnlistedProperty<?>[0]);
    }

    public abstract static class State extends ExtendedStateImplementation {
        protected State(Block block, ImmutableMap<IProperty<?>, Comparable<?>> properties,
                ImmutableMap<IUnlistedProperty<?>, Optional<?>> unlistedProperties, IBlockState clean) {
            super(block, properties, unlistedProperties, null, clean);
        }
    }
}
