package me.landon9999.thalliumfixes.client.distanthorizons;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.LogManager;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class DistantHorizonsLevelCleanup {
    private final MethodHandle cleanup;
    private int ticks;

    private DistantHorizonsLevelCleanup(MethodHandle cleanup) {
        this.cleanup = cleanup;
    }

    public static void register() {
        try {
            Class<?> wrapper = Class.forName("com.seibel.distanthorizons.common.wrappers.world.ClientLevelWrapper",
                    false, DistantHorizonsLevelCleanup.class.getClassLoader());
            if (hasCleanupTimer(wrapper)) return;
            MethodHandle cleanup = MethodHandles.publicLookup().findStatic(wrapper, "tickCleanup", MethodType.methodType(void.class));
            MinecraftForge.EVENT_BUS.register(new DistantHorizonsLevelCleanup(cleanup));
        } catch (ReflectiveOperationException e) {
            LogManager.getLogger("Thallium Fixes").info("Skipping dimension cleanup: this Distant Horizons build does not expose tickCleanup()", e);
        }
    }

    static boolean hasCleanupTimer(Class<?> wrapper) {
        try {
            wrapper.getDeclaredField("CLIENT_CLEANUP_TIMER");
            return true;
        } catch (NoSuchFieldException absent) {
            return false;
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) throws Throwable {
        if (event.phase != TickEvent.Phase.END || ++ticks < 20) return;
        ticks = 0;
        if (Minecraft.getMinecraft().world != null) cleanup.invokeExact();
    }
}
