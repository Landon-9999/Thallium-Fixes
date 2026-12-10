package me.landon9999.thalliumfixes.mixin.client.thaumcraft;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "thaumcraft.client.renderers.entity.construct.RenderCultistPortalLesser", remap = false)
public abstract class RenderCultistPortalLesserMixin {
    @WrapMethod(method = "renderPortal", remap = false)
    private void thalliumfixes$restorePortalState(@Coerce Object portal, double x, double y, double z,
                                                  float yaw, float partialTicks, Operation<Void> original) {
        GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_CURRENT_BIT | GL11.GL_ENABLE_BIT);
        try {
            original.call(portal, x, y, z, yaw, partialTicks);
        } finally {
            GL11.glPopAttrib();
        }
    }
}
