package me.landon9999.thalliumfixes.mixin.client.jei.transferguard;

import me.landon9999.thalliumfixes.client.jei.transfer.TransferInputGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yalter.mousetweaks.SimpleMouseState;

@Pseudo
@Mixin(value = SimpleMouseState.class, remap = false)
public abstract class SimpleMouseStateMixin {
    @Unique private GuiScreen thalliumfixes$heldScreen;
    @Unique private int thalliumfixes$heldButtons;

    @Inject(method = "clear", at = @At("HEAD"), require = 1, allow = 1)
    private void thalliumfixes$rememberHeldButtons(CallbackInfo ci) {
        GuiScreen screen = Minecraft.getMinecraft().currentScreen;
        if (TransferInputGuard.blocks(screen)) {
            thalliumfixes$heldButtons = thalliumfixes$physicalButtons();
            thalliumfixes$heldScreen = thalliumfixes$heldButtons == 0 ? null : screen;
        }
    }

    @Redirect(method = "isButtonPressed", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/input/Mouse;isButtonDown(I)Z"), require = 1, allow = 1)
    private boolean thalliumfixes$ignoreHeldButton(int button) {
        if (thalliumfixes$heldButtons == 0) return Mouse.isButtonDown(button);
        thalliumfixes$heldButtons &= thalliumfixes$heldScreen == Minecraft.getMinecraft().currentScreen
                ? thalliumfixes$physicalButtons() : 0;
        if (thalliumfixes$heldButtons == 0) thalliumfixes$heldScreen = null;
        return (thalliumfixes$heldButtons & (1 << button)) == 0 && Mouse.isButtonDown(button);
    }

    @Unique
    private static int thalliumfixes$physicalButtons() {
        return (Mouse.isButtonDown(0) ? 1 : 0) | (Mouse.isButtonDown(1) ? 2 : 0);
    }
}
