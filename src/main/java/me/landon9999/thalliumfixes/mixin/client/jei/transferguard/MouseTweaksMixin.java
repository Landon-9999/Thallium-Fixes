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
import yalter.mousetweaks.Config;
import yalter.mousetweaks.IMouseState;

@Pseudo
@Mixin(targets = "yalter.mousetweaks.Main", remap = false)
public abstract class MouseTweaksMixin {
    @Shadow public static Config config;
    @Shadow private static IMouseState mouseState;
    @Shadow private static GuiScreen oldGuiScreen;
    @Shadow private static Slot oldSelectedSlot;
    @Shadow private static Slot firstRightClickedSlot;
    @Shadow private static boolean oldRMBDown;
    @Shadow private static boolean disableForThisContainer;
    @Shadow private static boolean disableWheelForThisContainer;

    @Inject(method = "onMouseInput", at = @At("HEAD"), cancellable = true, require = 1, allow = 1)
    private static void thalliumfixes$guardInputEvent(CallbackInfo ci) {
        thalliumfixes$discardIfBlocked(Minecraft.getMinecraft().currentScreen, ci);
    }

    @Inject(method = "onUpdateInGui", at = @At(value = "INVOKE",
            target = "Lyalter/mousetweaks/IGuiScreenHandler;getSlotUnderMouse()Lnet/minecraft/inventory/Slot;"),
            cancellable = true, require = 1, allow = 1)
    private static void thalliumfixes$guardGuiUpdate(GuiScreen screen, CallbackInfo ci) {
        thalliumfixes$discardIfBlocked(screen, ci);
    }

    @Unique
    private static void thalliumfixes$discardIfBlocked(GuiScreen screen, CallbackInfo ci) {
        if (!TransferInputGuard.blocks(screen)) return;
        if (config.wheelTweak && (oldGuiScreen != screen || (!disableForThisContainer && !disableWheelForThisContainer))) {
            mouseState.consumeScrollAmount();
        }
        mouseState.clear();
        oldSelectedSlot = null;
        firstRightClickedSlot = null;
        oldRMBDown = false;
        ci.cancel();
    }
}
