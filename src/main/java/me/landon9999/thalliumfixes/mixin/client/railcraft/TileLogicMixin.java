package me.landon9999.thalliumfixes.mixin.client.railcraft;

import me.landon9999.thalliumfixes.client.railcraft.TankRenderCache;
import mods.railcraft.common.blocks.TileLogic;
import mods.railcraft.common.blocks.logic.Logic;
import mods.railcraft.common.blocks.logic.StructureLogic;
import mods.railcraft.common.blocks.structures.TileTank;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;

@Mixin(value = TileLogic.class, remap = false)
public abstract class TileLogicMixin implements TankRenderCache.Access {
    @Unique private TankRenderCache thalliumfixes$tankCache;

    @Override
    public TankRenderCache thalliumfixes$tankCache() {
        return thalliumfixes$tankCache;
    }

    @Redirect(method = "getLogic", at = @At(value = "INVOKE",
            target = "Lmods/railcraft/common/blocks/logic/Logic;getLogic(Ljava/lang/Class;)Ljava/util/Optional;"))
    private Optional<?> thalliumfixes$tankRoot(Logic root, Class<?> type) {
        if (type == StructureLogic.class && root instanceof StructureLogic && (Object) this instanceof TileTank) {
            World world = ((TileTank) (Object) this).getWorld();
            if (world != null && world.isRemote) {
                if (thalliumfixes$tankCache == null || thalliumfixes$tankCache.structure().get() != root) {
                    thalliumfixes$tankCache = new TankRenderCache((StructureLogic) root);
                }
                return thalliumfixes$tankCache.structure();
            }
        }
        return root.getLogic(type);
    }
}
