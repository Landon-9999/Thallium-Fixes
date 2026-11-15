package me.landon9999.thalliumfixes.mixin.server.collision;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.landon9999.thalliumfixes.server.collision.TranslatedCollisionBox;
import net.minecraft.block.Block;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;

import java.util.List;

@Mixin(Block.class)
public abstract class BlockCollisionBoxMixin {
    @WrapMethod(method = "addCollisionBoxToList(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/List;Lnet/minecraft/util/math/AxisAlignedBB;)V")
    private static void thalliumfixes$translateIntersectingBox(BlockPos pos, AxisAlignedBB query,
            List<AxisAlignedBB> boxes, AxisAlignedBB shape, Operation<Void> original) {
        if (!TranslatedCollisionBox.tryAdd(pos, query, boxes, shape)) {
            original.call(pos, query, boxes, shape);
        }
    }
}
