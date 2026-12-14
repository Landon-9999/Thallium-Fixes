package me.landon9999.thalliumfixes.client.railcraft;

import mods.railcraft.common.blocks.logic.FluidLogic;
import mods.railcraft.common.blocks.logic.Logic;
import mods.railcraft.common.blocks.logic.StructureLogic;
import mods.railcraft.common.blocks.logic.ValveLogic;

import java.util.Optional;

public final class TankRenderCache {
    public interface Access {
        TankRenderCache thalliumfixes$tankCache();
    }

    private final Optional<StructureLogic> structure;
    private Optional<ValveLogic> valve;
    private Logic kernel;
    private Optional<FluidLogic> fluid;

    public TankRenderCache(StructureLogic root) {
        structure = Optional.of(root);
    }

    public Optional<StructureLogic> structure() {
        return structure;
    }

    public Optional<ValveLogic> valve() {
        if (valve == null) valve = structure.get().getLogic(ValveLogic.class);
        return valve;
    }

    public Optional<FluidLogic> fluid() {
        StructureLogic root = structure.get();
        if (kernel != root.kernel) {
            fluid = root.getKernel(FluidLogic.class);
            kernel = root.kernel;
        }
        return fluid;
    }
}
