package me.landon9999.thalliumfixes.mixin.compat.bloodmagic;

import me.landon9999.thalliumfixes.compat.bloodmagic.BloodMagicWorldCleanup;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Pseudo
@Mixin(targets = "WayofTime.bloodmagic.util.handler.event.GenericHandler", remap = false)
public abstract class GenericHandlerMixin {
    @Shadow
    public static Map<World, ?> forceSpawnMap;

    @Shadow
    public static Map<World, ?> preventSpawnMap;

    @Inject(method = "onWorldUnload(Lnet/minecraftforge/event/world/WorldEvent$Unload;)V", at = @At("TAIL"))
    private static void thalliumfixes$releaseSpawningWorld(WorldEvent.Unload event, CallbackInfo callback) {
        BloodMagicWorldCleanup.unload(forceSpawnMap, preventSpawnMap, event.getWorld());
    }
}
