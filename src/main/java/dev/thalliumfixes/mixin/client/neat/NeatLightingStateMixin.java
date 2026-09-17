// SPDX-License-Identifier: LGPL-3.0-only
package dev.thalliumfixes.mixin.client.neat;

import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import dev.thalliumfixes.core.ClientFixesConfig;

@Pseudo
@Mixin(targets = "vazkii.neat.HealthBarRenderer", remap = false)
public abstract class NeatLightingStateMixin {
    @Redirect(method = "renderHealthBar", at = @At(value = "INVOKE",
            target = "Lorg/lwjgl/opengl/GL11;glGetBoolean(I)Z"), require = 0)
    private boolean thalliumfixes$useCachedLightingState(int capability) {
        if (capability == GL11.GL_LIGHTING && ClientFixesConfig.cachedNeatLightingState) {
            return GlStateManager.lightingState.currentState;
        }
        return GL11.glGetBoolean(capability);
    }
}
