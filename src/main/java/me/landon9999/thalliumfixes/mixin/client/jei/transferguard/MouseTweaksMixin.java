package me.landon9999.thalliumfixes.mixin.client.jei.transferguard;

import me.landon9999.thalliumfixes.client.jei.transfer.TransferInputGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Field;

@Pseudo
@Mixin(targets = "yalter.mousetweaks.Main", remap = false)
public abstract class MouseTweaksMixin {
    @Unique private static MethodHandle thalliumfixes$clearMouseState;
    @Shadow private static GuiScreen oldGuiScreen;
    @Shadow private static Slot oldSelectedSlot;
    @Shadow private static Slot firstRightClickedSlot;
    @Shadow private static boolean oldRMBDown;
    @Shadow private static boolean disableForThisContainer;

    @Shadow
    private static void handleWheel(Slot slot) {
        throw new AssertionError();
    }

    @Inject(method = {"onMouseInput", "onUpdateInGame"}, at = @At("HEAD"), cancellable = true, require = 2, allow = 2)
    private static void thalliumfixes$discardIfBlocked(CallbackInfo ci) throws Throwable {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (!TransferInputGuard.blocks(screen)) return;
        if (oldGuiScreen != screen || !disableForThisContainer) handleWheel(null);
        if (thalliumfixes$clearMouseState == null) {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            Field state = lookup.lookupClass().getDeclaredField("mouseState");
            MethodHandle clear = lookup.findVirtual(state.getType(), "clear", MethodType.methodType(void.class));
            thalliumfixes$clearMouseState = MethodHandles.filterReturnValue(lookup.unreflectGetter(state), clear);
        }
        thalliumfixes$clearMouseState.invokeExact();
        oldSelectedSlot = null;
        firstRightClickedSlot = null;
        oldRMBDown = false;
        ci.cancel();
    }
}
