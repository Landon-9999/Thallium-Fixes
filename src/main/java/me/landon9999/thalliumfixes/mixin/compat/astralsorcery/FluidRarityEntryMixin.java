package me.landon9999.thalliumfixes.mixin.compat.astralsorcery;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.landon9999.thalliumfixes.compat.astralsorcery.AstralFluidSelection;
import me.landon9999.thalliumfixes.compat.astralsorcery.FluidRarityEntryAccess;
import hellfirepvp.astralsorcery.common.base.FluidRarityRegistry.FluidRarityEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FluidRarityEntry.class, remap = false)
public abstract class FluidRarityEntryMixin implements FluidRarityEntryAccess {
    @Unique
    private int[] thalliumfixes$allowedDimensions;

    @Override
    public int[] thalliumfixes$getAllowedDimensions() {
        return thalliumfixes$allowedDimensions;
    }

    @Override
    public void thalliumfixes$setAllowedDimensions(int[] dimensions) {
        thalliumfixes$allowedDimensions = dimensions;
    }

    @WrapMethod(method = "deserialize")
    private static FluidRarityEntry thalliumfixes$deserializeDimensions(String input, Operation<FluidRarityEntry> original) {
        String[] fields = input.split(";", -1);
        if (fields.length != 5) return original.call(input);
        int[] dimensions;
        try {
            dimensions = AstralFluidSelection.parseDimensions(fields[4]);
        } catch (NumberFormatException invalidDimension) {
            return null;
        }
        FluidRarityEntry entry = original.call(input);
        if (entry == null) entry = original.call(input.substring(0, input.lastIndexOf(';')));
        if (entry != null) ((FluidRarityEntryAccess) entry).thalliumfixes$setAllowedDimensions(dimensions);
        return entry;
    }

    @Inject(method = "serialize", at = @At("RETURN"), cancellable = true)
    private void thalliumfixes$serializeDimensions(CallbackInfoReturnable<String> callback) {
        if (thalliumfixes$allowedDimensions == null) return;
        String serialized = callback.getReturnValue();
        if (serialized.split(";", -1).length != 4) return;
        StringBuilder result = new StringBuilder(serialized).append(';');
        for (int i = 0; i < thalliumfixes$allowedDimensions.length; i++) {
            if (i > 0) result.append(',');
            result.append(thalliumfixes$allowedDimensions[i]);
        }
        callback.setReturnValue(result.toString());
    }
}
