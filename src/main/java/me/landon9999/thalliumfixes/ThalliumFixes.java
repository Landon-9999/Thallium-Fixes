package me.landon9999.thalliumfixes;

import me.landon9999.thalliumfixes.client.distanthorizons.DistantHorizonsLevelCleanup;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectRecipeIndex;
import me.landon9999.thalliumfixes.client.thaumcraft.AspectTooltipPass;
import me.landon9999.thalliumfixes.core.Fix;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import me.landon9999.thalliumfixes.network.TransferBarrier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLLoadCompleteEvent;
import net.minecraftforge.fml.common.event.FMLModIdMappingEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(modid = "thalliumfixes", name = "Thallium Fixes", version = Tags.VERSION,
    guiFactory = "me.landon9999.thalliumfixes.client.ClientConfigGuiFactory",
    acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*",
    dependencies = "required-after:forge@[14.23.5.2847,);after:thalliumrelauncher;after:jei;")
public final class ThalliumFixes {
    private boolean aspectIndexEnabled;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        TransferBarrier.register(event.getSide());
    }

    @Mod.EventHandler
    @SideOnly(Side.CLIENT)
    public void loadComplete(FMLLoadCompleteEvent event) {
        if (ThalliumFixesConfig.allowClientFix(Fix.CLEANUP_DISTANT_HORIZONS_LEVELS)) DistantHorizonsLevelCleanup.register();
        aspectIndexEnabled = ThalliumFixesConfig.allowMixinConfig("mixins.thalliumfixes.thaumcraft-aspects.json");
        if (aspectIndexEnabled) {
            MinecraftForge.EVENT_BUS.register(AspectTooltipPass.class);
            AspectRecipeIndex.register();
        }
    }

    @Mod.EventHandler
    @SideOnly(Side.CLIENT)
    public void remap(FMLModIdMappingEvent event) {
        if (aspectIndexEnabled) AspectRecipeIndex.invalidate();
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        TransferBarrier.serverStopped();
    }
}
