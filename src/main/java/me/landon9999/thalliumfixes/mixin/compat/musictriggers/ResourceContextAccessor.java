package me.landon9999.thalliumfixes.mixin.compat.musictriggers;

import mods.thecomputerizer.musictriggers.api.data.trigger.ResourceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = ResourceContext.class, remap = false)
public interface ResourceContextAccessor {
    @Accessor("defaultDisplay")
    boolean thalliumfixes$isDefaultDisplay();

    @Accessor("defaultResource")
    boolean thalliumfixes$isDefaultResource();
}
