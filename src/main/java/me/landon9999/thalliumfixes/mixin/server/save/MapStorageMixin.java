package me.landon9999.thalliumfixes.mixin.server.save;

import me.landon9999.thalliumfixes.server.save.AsyncSavedDataWriter;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Map;

@Mixin(MapStorage.class)
public abstract class MapStorageMixin {
    @Shadow
    @Final
    private ISaveHandler saveHandler;
    @Shadow
    @Final
    private List<WorldSavedData> loadedDataList;
    @Shadow
    protected Map<String, WorldSavedData> loadedDataMap;
    @Unique
    private AsyncSavedDataWriter.Storage thalliumFixes$storage;
    @Unique
    private AsyncSavedDataWriter thalliumFixes$writer;

    @Inject(method = "saveAllData", at = @At("HEAD"), cancellable = true)
    private void thalliumFixes$saveSnapshots(CallbackInfo ci) {
        AsyncSavedDataWriter writer = AsyncSavedDataWriter.current();
        if (this.thalliumFixes$writer != null && this.thalliumFixes$writer != writer) {
            this.thalliumFixes$writer.flush();
            this.thalliumFixes$writer = null;
        }
        if (writer == null || this.saveHandler == null) {
            return;
        }
        if (this.thalliumFixes$storage == null) {
            this.thalliumFixes$storage = new AsyncSavedDataWriter.Storage(
                    (MapStorage) (Object) this, this.loadedDataList, this.saveHandler::getMapFileFromName);
        }
        this.thalliumFixes$writer = writer;
        writer.save(this.thalliumFixes$storage);
        ci.cancel();
    }

    @Inject(method = "getOrLoadData", at = @At("HEAD"))
    private void thalliumFixes$finishPendingLoad(Class<? extends WorldSavedData> clazz, String dataIdentifier,
                                                CallbackInfoReturnable<WorldSavedData> cir) {
        if (this.thalliumFixes$writer != null && !this.loadedDataMap.containsKey(dataIdentifier)) {
            this.thalliumFixes$writer.beforeLoad(this.thalliumFixes$storage, dataIdentifier);
        }
    }
}
