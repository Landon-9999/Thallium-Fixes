package me.landon9999.thalliumfixes.mixin.client.totf;

import me.landon9999.thalliumfixes.client.totf.GnossicAttackIndex;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Iterator;
import java.util.List;

@Pseudo
@Mixin(targets = "com.windanesz.tracesofthefallen.client.gui.GnossicVignetteOverlay", remap = false)
public abstract class GnossicVignetteOverlayMixin {
    @Redirect(method = "onRenderOverlay", at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"), allow = 1)
    private static Iterator<Entity> thalliumfixes$attackingGnossics(List<Entity> loadedEntities) {
        return GnossicAttackIndex.attackers(Minecraft.getMinecraft().world);
    }
}
