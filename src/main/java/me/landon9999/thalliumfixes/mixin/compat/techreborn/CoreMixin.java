package me.landon9999.thalliumfixes.mixin.compat.techreborn;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.landon9999.thalliumfixes.compat.techreborn.TileRegistrations;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

import java.util.Map;

@Pseudo
@Mixin(targets = "techreborn.Core", remap = false)
public abstract class CoreMixin {
    @WrapOperation(method = "preinit", at = @At(value = "INVOKE",
            target = "Lreborncore/api/scriba/TileRegistrationManager;registerTiles()V"))
    private void thalliumfixes$registerTiles(@Coerce Object manager, Operation<Void> original,
                                             FMLPreInitializationEvent event) {
        if (!(manager instanceof TileRegistrationManagerAccessor)) {
            original.call(manager);
            return;
        }
        TileRegistrationManagerAccessor scriba = (TileRegistrationManagerAccessor) manager;
        Map<ResourceLocation, Class<? extends TileEntity>> registered = scriba.thalliumfixes$getRegisteredTiles();
        Map<ResourceLocation, Class<? extends TileEntity>> tiles = TileRegistrations.discover(event.getAsmData(),
                event.getSourceFile(), scriba.thalliumfixes$getDomain(), getClass().getClassLoader());
        if (tiles == null || !registered.isEmpty()) {
            original.call(manager);
            return;
        }
        for (Map.Entry<ResourceLocation, Class<? extends TileEntity>> tile : tiles.entrySet()) {
            GameRegistry.registerTileEntity(tile.getValue(), tile.getKey());
            registered.put(tile.getKey(), tile.getValue());
        }
    }
}
