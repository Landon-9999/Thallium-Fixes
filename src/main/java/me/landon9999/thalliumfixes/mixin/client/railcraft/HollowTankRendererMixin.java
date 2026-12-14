package me.landon9999.thalliumfixes.mixin.client.railcraft;

import me.landon9999.thalliumfixes.client.railcraft.TankRenderCache;
import mods.railcraft.client.render.tesr.TESRHollowTank;
import mods.railcraft.common.blocks.logic.FluidLogic;
import mods.railcraft.common.blocks.logic.StructureLogic;
import mods.railcraft.common.blocks.logic.ValveLogic;
import mods.railcraft.common.blocks.structures.TileTank;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

@Mixin(value = TESRHollowTank.class, remap = false)
public abstract class HollowTankRendererMixin {
    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lmods/railcraft/common/blocks/structures/TileTank;getLogic(Ljava/lang/Class;)Ljava/util/Optional;"))
    private Optional<StructureLogic> thalliumfixes$visiblePart(TileTank tile, Class<StructureLogic> type) {
        Optional<StructureLogic> structure = tile.getLogic(type);
        TankRenderCache cache = ((TankRenderCache.Access) tile).thalliumfixes$tankCache();
        if (cache != null && cache.structure().get() == structure.orElse(null)
                && !structure.get().isValidMaster() && !cache.valve().isPresent()) {
            return Optional.empty();
        }
        return structure;
    }

    @Redirect(method = "lambda$render$3", at = @At(value = "INVOKE",
            target = "Lmods/railcraft/common/blocks/logic/StructureLogic;getLogic(Ljava/lang/Class;)Ljava/util/Optional;"))
    private Optional<ValveLogic> thalliumfixes$valve(StructureLogic root, Class<ValveLogic> type,
            double x, double y, double z, TileTank tile, StructureLogic structure) {
        TankRenderCache cache = ((TankRenderCache.Access) tile).thalliumfixes$tankCache();
        return cache != null && cache.structure().get() == root ? cache.valve() : root.getLogic(type);
    }

    @Redirect(method = "lambda$render$3", at = @At(value = "INVOKE",
            target = "Lmods/railcraft/common/blocks/logic/StructureLogic;getKernel(Ljava/lang/Class;)Ljava/util/Optional;"))
    private Optional<FluidLogic> thalliumfixes$fluid(StructureLogic root, Class<FluidLogic> type,
            double x, double y, double z, TileTank tile, StructureLogic structure) {
        TankRenderCache cache = ((TankRenderCache.Access) tile).thalliumfixes$tankCache();
        return cache != null && cache.structure().get() == root ? cache.fluid() : root.getKernel(type);
    }
}
