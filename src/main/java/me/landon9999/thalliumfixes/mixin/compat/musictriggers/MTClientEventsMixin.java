package me.landon9999.thalliumfixes.mixin.compat.musictriggers;

import me.landon9999.thalliumfixes.compat.musictriggers.PendingAdvancements;
import mods.thecomputerizer.musictriggers.api.client.MTClientEvents;
import mods.thecomputerizer.musictriggers.api.data.trigger.ResourceContext;
import mods.thecomputerizer.theimpossiblelibrary.api.common.advancement.AdvancementAPI;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MTClientEvents.class, remap = false)
public abstract class MTClientEventsMixin {
    @Redirect(method = "onAdvancement", at = @At(value = "FIELD", opcode = Opcodes.PUTSTATIC,
            target = "Lmods/thecomputerizer/musictriggers/api/client/MTClientEvents;recentAdvancement:Lmods/thecomputerizer/theimpossiblelibrary/api/common/advancement/AdvancementAPI;"))
    private static void thalliumfixes$queueAdvancement(AdvancementAPI<?> advancement) {
        if (advancement != null) PendingAdvancements.CLIENT.add(advancement.getID());
    }

    @Inject(method = "checkAdvancement", at = @At("HEAD"), cancellable = true)
    private static void thalliumfixes$checkAdvancement(ResourceContext context, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(PendingAdvancements.CLIENT.consume(id -> context.checkMatch(id.toString(), id.getPath())));
    }

    @Inject(method = "onClientDisconnected", at = @At("HEAD"))
    private static void thalliumfixes$clearAdvancements(CallbackInfo ci) {
        PendingAdvancements.CLIENT.clear();
    }
}
