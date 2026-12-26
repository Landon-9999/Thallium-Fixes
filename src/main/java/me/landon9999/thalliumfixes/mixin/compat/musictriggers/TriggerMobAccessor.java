package me.landon9999.thalliumfixes.mixin.compat.musictriggers;

import mods.thecomputerizer.musictriggers.api.data.trigger.holder.TriggerMob;
import mods.thecomputerizer.theimpossiblelibrary.api.common.entity.EntityAPI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin(value = TriggerMob.class, remap = false)
public interface TriggerMobAccessor {
    @Accessor("cachedEntities")
    Set<EntityAPI<?, ?>> thalliumfixes$getCachedEntities();
}
