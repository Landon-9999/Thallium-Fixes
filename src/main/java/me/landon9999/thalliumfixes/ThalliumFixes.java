package me.landon9999.thalliumfixes;

import me.landon9999.thalliumfixes.network.TransferBarrier;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;

@Mod(modid = "thalliumfixes", name = "Thallium Fixes", version = Tags.VERSION,
    guiFactory = "me.landon9999.thalliumfixes.client.ClientConfigGuiFactory",
    acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*",
    dependencies = "required-after:forge@[14.23.5.2847,);required-after:lwjgl3ify;after:jei;")
public final class ThalliumFixes {
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        TransferBarrier.register(event.getSide());
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        TransferBarrier.serverStopped();
    }
}
