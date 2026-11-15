// SPDX-License-Identifier: GPL-3.0-only
package me.landon9999.thalliumfixes.mixin.client.neat;

import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import me.landon9999.thalliumfixes.core.Fix;

@Pseudo
@Mixin(targets = "vazkii.neat.HealthBarRenderer", remap = false)
public abstract class NeatLightingStateMixin {
    @Redirect(method = "renderHealthBar", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/opengl/GL11;glGetBoolean(I)Z"), require = 0)
    private boolean thalliumfixes$useCachedLightingState(int capability) {
        if (capability == GL11.GL_LIGHTING && Fix.CACHED_NEAT_LIGHTING_STATE.enabled()) {
            return GlStateManager.lightingState.currentState;
        }
        return GL11.glGetBoolean(capability);
    }
}
