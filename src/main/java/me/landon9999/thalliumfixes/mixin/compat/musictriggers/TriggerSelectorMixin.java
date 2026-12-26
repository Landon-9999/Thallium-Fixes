package me.landon9999.thalliumfixes.mixin.compat.musictriggers;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.landon9999.thalliumfixes.compat.musictriggers.MobScans;
import mods.thecomputerizer.musictriggers.api.data.trigger.TriggerContext;
import mods.thecomputerizer.musictriggers.api.data.trigger.TriggerSelector;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(value = TriggerSelector.class, remap = false)
public abstract class TriggerSelectorMixin {
    @Shadow @Final protected TriggerContext context;

    @WrapMethod(method = "select(Z)V")
    private void thalliumfixes$scopeMobScans(boolean unpaused, Operation<Void> original) {
        if (!(context instanceof MobScans.Owner)) {
            original.call(unpaused);
            return;
        }
        MobScans.Owner owner = (MobScans.Owner) context;
        MobScans previous = owner.thalliumfixes$swapScans(new MobScans());
        try {
            original.call(unpaused);
        } finally {
            owner.thalliumfixes$swapScans(previous);
        }
    }
}
