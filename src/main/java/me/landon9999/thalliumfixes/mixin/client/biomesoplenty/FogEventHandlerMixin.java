package me.landon9999.thalliumfixes.mixin.client.biomesoplenty;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.ref.WeakReference;

@Pseudo
@Mixin(targets = "biomesoplenty.common.handler.FogEventHandler", remap = false)
public abstract class FogEventHandlerMixin {
    @Shadow
    private static boolean fogInit;

    @Shadow
    private static void renderFog(int fogMode, float distance, float start) {
        throw new AssertionError();
    }

    @Unique
    private static WeakReference<World> thalliumfixes$fogWorld = new WeakReference<>(null);

    @Unique
    private static long thalliumfixes$fogX;

    @Unique
    private static long thalliumfixes$fogZ;

    @Unique
    private static int thalliumfixes$farPlaneDistance;

    @Unique
    private static float thalliumfixes$fogDistance;

    @Unique
    private static float thalliumfixes$fogStart;

    @Unique
    private static boolean thalliumfixes$fogValid;

    @Unique
    @SubscribeEvent
    public void thalliumfixes$onChunkChange(ChunkEvent event) {
        if (!event.getWorld().isRemote || !thalliumfixes$fogValid || thalliumfixes$fogWorld.get() != event.getWorld()) return;
        Chunk chunk = event.getChunk();
        if (thalliumfixes$overlapsFogScan(thalliumfixes$fogX, chunk.x)
                && thalliumfixes$overlapsFogScan(thalliumfixes$fogZ, chunk.z)) {
            thalliumfixes$fogValid = false;
        }
    }

    @Unique
    private static boolean thalliumfixes$overlapsFogScan(long coordinate, int chunk) {
        int center = MathHelper.floor(Double.longBitsToDouble(coordinate));
        return chunk >= ((center - 20) >> 4) && chunk <= ((center + 20) >> 4);
    }

    @Inject(method = "onRenderFog", at = @At("HEAD"), cancellable = true)
    private void thalliumfixes$reuseFog(EntityViewRenderEvent.RenderFogEvent event, CallbackInfo ci) {
        Entity entity = event.getEntity();
        World world = entity.world;
        long x = Double.doubleToLongBits(entity.posX);
        long z = Double.doubleToLongBits(entity.posZ);
        int farPlaneDistance = Float.floatToIntBits(event.getFarPlaneDistance());

        if (thalliumfixes$fogValid
                && thalliumfixes$fogWorld.get() == world
                && thalliumfixes$fogX == x
                && thalliumfixes$fogZ == z
                && thalliumfixes$farPlaneDistance == farPlaneDistance) {
            renderFog(event.getFogMode(), thalliumfixes$fogDistance, thalliumfixes$fogStart);
            ci.cancel();
            return;
        }

        if (thalliumfixes$fogWorld.get() != world) {
            thalliumfixes$fogWorld = new WeakReference<>(world);
        }

        thalliumfixes$fogX = x;
        thalliumfixes$fogZ = z;
        thalliumfixes$farPlaneDistance = farPlaneDistance;
        thalliumfixes$fogValid = false;
        fogInit = false;
    }

    @Redirect(method = "onRenderFog", at = @At(value = "INVOKE", target = "Lbiomesoplenty/common/handler/FogEventHandler;renderFog(IFF)V"))
    private void thalliumfixes$cacheFog(int fogMode, float distance, float start) {
        thalliumfixes$fogDistance = distance;
        thalliumfixes$fogStart = start;
        thalliumfixes$fogValid = true;
        renderFog(fogMode, distance, start);
    }

    @Redirect(method = "renderFog", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glFogf(IF)V"))
    private static void thalliumfixes$captureFog(int parameter, float value) {
        if (parameter == GL11.GL_FOG_START) {
            GlStateManager.setFogStart(value);
        } else if (parameter == GL11.GL_FOG_END) {
            GlStateManager.setFogEnd(value);
        } else {
            GL11.glFogf(parameter, value);
        }
    }
}
