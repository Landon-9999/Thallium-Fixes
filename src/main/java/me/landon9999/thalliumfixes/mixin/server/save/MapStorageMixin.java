package me.landon9999.thalliumfixes.mixin.server.save;

import me.landon9999.thalliumfixes.server.save.AsyncSavedDataWriter;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.MapStorage;
import net.minecraft.world.storage.WorldSavedData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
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
    private static final Logger thalliumFixes$LOGGER = LogManager.getLogger("Thallium Fixes");
    @Unique
    private AsyncSavedDataWriter thalliumFixes$writer;

    @Inject(method = "saveAllData", at = @At("HEAD"), cancellable = true)
    private void thalliumFixes$saveSnapshots(CallbackInfo ci) {
        AsyncSavedDataWriter writer = AsyncSavedDataWriter.current();
        if (this.thalliumFixes$writer != null && this.thalliumFixes$writer != writer) {
            this.thalliumFixes$writer.flush();
        }
        if (writer == null) {
            return;
        }
        this.thalliumFixes$writer = writer;

        for (int i = 0; i < this.loadedDataList.size(); i++) {
            WorldSavedData data = this.loadedDataList.get(i);
            if (!data.isDirty()) {
                continue;
            }
            try {
                if (this.saveHandler != null) {
                    File file = this.saveHandler.getMapFileFromName(data.mapName);
                    if (file != null) {
                        writer.save(file, data);
                    }
                }
                data.setDirty(false);
            } catch (Exception e) {
                thalliumFixes$LOGGER.error("Failed to snapshot world data {}", data.mapName, e);
            }
        }
        ci.cancel();
    }

    @Inject(method = "getOrLoadData", at = @At("HEAD"))
    private void thalliumFixes$finishPendingLoad(Class<? extends WorldSavedData> clazz, String dataIdentifier,
                                                CallbackInfoReturnable<WorldSavedData> cir) {
        if (this.thalliumFixes$writer != null && !this.loadedDataMap.containsKey(dataIdentifier)) {
            this.thalliumFixes$writer.flush();
        }
    }
}
