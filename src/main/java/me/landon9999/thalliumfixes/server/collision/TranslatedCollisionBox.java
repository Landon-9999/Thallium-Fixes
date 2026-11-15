package me.landon9999.thalliumfixes.server.collision;

import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;

public final class TranslatedCollisionBox {
    private TranslatedCollisionBox() {
    }

    public static boolean tryAdd(BlockPos pos, AxisAlignedBB query, List<AxisAlignedBB> boxes,
            AxisAlignedBB shape) {
        if (shape == null) return true;
        if (shape.getClass() != AxisAlignedBB.class || query == null
                || query.getClass() != AxisAlignedBB.class) return false;

        double x1 = shape.minX + (double)pos.getX();
        double y1 = shape.minY + (double)pos.getY();
        double z1 = shape.minZ + (double)pos.getZ();
        double x2 = shape.maxX + (double)pos.getX();
        double y2 = shape.maxY + (double)pos.getY();
        double z2 = shape.maxZ + (double)pos.getZ();

        if (query.minX < Math.max(x1, x2) && query.maxX > Math.min(x1, x2)
                && query.minY < Math.max(y1, y2) && query.maxY > Math.min(y1, y2)
                && query.minZ < Math.max(z1, z2) && query.maxZ > Math.min(z1, z2)) {
            boxes.add(new AxisAlignedBB(x1, y1, z1, x2, y2, z2));
        }
        return true;
    }
}
