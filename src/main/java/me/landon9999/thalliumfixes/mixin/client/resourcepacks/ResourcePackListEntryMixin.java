package me.landon9999.thalliumfixes.mixin.client.resourcepacks;

import com.llamalad7.mixinextras.sugar.Local;
import me.landon9999.thalliumfixes.client.resourcepacks.PackTextLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.ResourcePackListEntry;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResourcePackListEntry.class)
public abstract class ResourcePackListEntryMixin {
    @Shadow @Final protected Minecraft mc;
    @Unique private PackTextLayout thalliumfixes$layout;

    @Inject(method = "drawEntry", cancellable = true, at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I"))
    private void thalliumfixes$drawText(int index, int x, int y, int width, int height, int mouseX, int mouseY,
                                        boolean hovered, float partialTicks, CallbackInfo ci,
                                        @Local(ordinal = 0) String name, @Local(ordinal = 1) String description) {
        if (thalliumfixes$layout == null || !thalliumfixes$layout.matches(mc.fontRenderer, name, description)) {
            thalliumfixes$layout = new PackTextLayout(mc.fontRenderer, name, description);
        }
        thalliumfixes$layout.draw(x, y);
        ci.cancel();
    }
}
