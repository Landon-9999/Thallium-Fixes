package me.landon9999.thalliumfixes.mixin.compat.techreborn;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.concurrent.ConcurrentHashMap;

@Pseudo
@Mixin(targets = "reborncore.api.scriba.TileRegistrationManager", remap = false)
public interface TileRegistrationManagerAccessor {
    @Accessor("domain")
    String thalliumfixes$getDomain();

    @Accessor("registeredTiles")
    ConcurrentHashMap<ResourceLocation, Class<? extends TileEntity>> thalliumfixes$getRegisteredTiles();
}
