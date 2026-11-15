package me.landon9999.thalliumfixes;

import net.minecraftforge.fml.common.Mod;

@Mod(modid = "thalliumfixes", name = "Thallium Fixes", version = Tags.VERSION,
    guiFactory = "me.landon9999.thalliumfixes.client.ClientConfigGuiFactory",
    acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*",
    dependencies = "required-after:forge@[14.23.5.2847,);required-after:lwjgl3ify;after:jei;")
public final class ThalliumFixes {
}
