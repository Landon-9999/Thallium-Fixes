package me.landon9999.thalliumfixes.mixin.compat.astralsorcery;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import me.landon9999.thalliumfixes.compat.astralsorcery.AstralFluidSelection;
import hellfirepvp.astralsorcery.common.base.FluidRarityRegistry;
import hellfirepvp.astralsorcery.common.base.FluidRarityRegistry.FluidRarityEntry;
import net.minecraftforge.event.world.ChunkDataEvent;
import net.minecraftforge.fluids.FluidRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Random;

@Mixin(value = FluidRarityRegistry.class, remap = false)
public abstract class FluidRarityRegistryMixin {
    @Shadow
    private static List<FluidRarityEntry> rarityList;

    @WrapOperation(method = "onChLoad", at = @At(value = "INVOKE",
            target = "Lhellfirepvp/astralsorcery/common/base/FluidRarityRegistry;selectFluidEntry(Ljava/util/Random;)Lhellfirepvp/astralsorcery/common/base/FluidRarityRegistry$FluidRarityEntry;"))
    private FluidRarityEntry thalliumfixes$selectDimensionFluid(Random random, Operation<FluidRarityEntry> original,
            @Local(argsOnly = true) ChunkDataEvent.Load event) {
        if (!AstralFluidSelection.needsDimensionSelection(rarityList)) return original.call(random);
        FluidRarityEntry entry = AstralFluidSelection.select(random, rarityList, event.getWorld().provider.getDimension());
        return entry == null || entry.fluid == null || entry.fluid.equals(FluidRegistry.WATER) ? null : entry;
    }
}
