// SPDX-License-Identifier: GPL-3.0-only
package me.landon9999.thalliumfixes.mixin.client.fluid;

import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;
import net.minecraftforge.fluids.BlockFluidBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import me.landon9999.thalliumfixes.client.fluid.FluidExtendedBlockState;
import me.landon9999.thalliumfixes.client.fluid.FluidPositionAccess;
import me.landon9999.thalliumfixes.core.Fix;

@Mixin(value = BlockFluidBase.class, remap = false)
public abstract class BlockFluidBaseMixin {
    @Unique
    private static final ThreadLocal<BlockPos.MutableBlockPos> THALLIUMFIXES$FLUID_POS =
            ThreadLocal.withInitial(BlockPos.MutableBlockPos::new);

    @Redirect(
            method = "getExtendedState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraftforge/common/property/IExtendedBlockState;withProperty(Lnet/minecraftforge/common/property/IUnlistedProperty;Ljava/lang/Object;)Lnet/minecraftforge/common/property/IExtendedBlockState;"
            )
    )
    private IExtendedBlockState thalliumfixes$batchFluidProperties(IExtendedBlockState state,
            IUnlistedProperty<Object> property, Object value) {
        if (!Fix.FORGE_FLUID_ALLOCATIONS.enabled()) {
            return state.withProperty(property, value);
        }
        FluidExtendedBlockState batchedState = state instanceof FluidExtendedBlockState
                ? (FluidExtendedBlockState)state
                : new FluidExtendedBlockState(state);
        return batchedState.withProperty(property, value);
    }

    @Redirect(
            method = "getExtendedState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/BlockPos;add(III)Lnet/minecraft/util/math/BlockPos;",
                    remap = true
            ),
            remap = false
    )
    private BlockPos thalliumfixes$reuseAddedFluidPos(BlockPos instance, int x, int y, int z,
            IBlockState oldState, IBlockAccess world, BlockPos pos) {
        if (!Fix.FORGE_FLUID_ALLOCATIONS.enabled() || !FluidPositionAccess.canReuse(world)) {
            return instance.add(x, y, z);
        }
        return THALLIUMFIXES$FLUID_POS.get().setPos(
                instance.getX() + x,
                instance.getY() + y,
                instance.getZ() + z
        );
    }

    @Redirect(
            method = "getExtendedState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/BlockPos;down(I)Lnet/minecraft/util/math/BlockPos;",
                    remap = true
            ),
            remap = false
    )
    private BlockPos thalliumfixes$reuseLowerFluidPos(BlockPos instance, int amount,
            IBlockState oldState, IBlockAccess world, BlockPos pos) {
        if (!Fix.FORGE_FLUID_ALLOCATIONS.enabled() || !FluidPositionAccess.canReuse(world)) {
            return instance.down(amount);
        }
        return THALLIUMFIXES$FLUID_POS.get().setPos(
                instance.getX(),
                instance.getY() - amount,
                instance.getZ()
        );
    }

    @Redirect(
            method = "getExtendedState",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/math/BlockPos;offset(Lnet/minecraft/util/EnumFacing;)Lnet/minecraft/util/math/BlockPos;",
                    remap = true
            ),
            remap = false
    )
    private BlockPos thalliumfixes$reuseOffsetFluidPos(BlockPos instance, EnumFacing facing,
            IBlockState oldState, IBlockAccess world, BlockPos pos) {
        if (!Fix.FORGE_FLUID_ALLOCATIONS.enabled() || !FluidPositionAccess.canReuse(world)) {
            return instance.offset(facing);
        }
        return THALLIUMFIXES$FLUID_POS.get().setPos(
                instance.getX() + facing.getXOffset(),
                instance.getY() + facing.getYOffset(),
                instance.getZ() + facing.getZOffset()
        );
    }

    @Inject(method = "getExtendedState", at = @At("RETURN"))
    private void thalliumfixes$sealFluidState(IBlockState oldState, IBlockAccess world, BlockPos pos,
            CallbackInfoReturnable<IBlockState> cir) {
        if (cir.getReturnValue() instanceof FluidExtendedBlockState) {
            ((FluidExtendedBlockState)cir.getReturnValue()).seal();
        }
    }
}
