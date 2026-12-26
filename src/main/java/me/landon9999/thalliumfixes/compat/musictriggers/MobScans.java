package me.landon9999.thalliumfixes.compat.musictriggers;

import mods.thecomputerizer.theimpossiblelibrary.api.common.entity.EntityAPI;
import mods.thecomputerizer.theimpossiblelibrary.api.shapes.Box;
import mods.thecomputerizer.theimpossiblelibrary.api.wrappers.WrapperHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.IMob;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class MobScans {
    public interface Owner {
        MobScans thalliumfixes$swapScans(MobScans scans);
    }

    private Scan first;

    public Set<EntityAPI<?, ?>> entities(World world, Box box, boolean hostileOnly) {
        AxisAlignedBB bounds = new AxisAlignedBB(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
        for (Scan scan = first; scan != null; scan = scan.next) {
            if (scan.world == world && scan.bounds.equals(bounds)) return scan.entities(hostileOnly);
        }
        first = new Scan(world, bounds, first);
        return first.entities(hostileOnly);
    }

    private static final class Scan {
        private final World world;
        private final AxisAlignedBB bounds;
        private final Scan next;
        private final Set<EntityAPI<?, ?>> candidates = new HashSet<>();
        private List<Entity> pending;
        private boolean hostilesAdded;

        private Scan(World world, AxisAlignedBB bounds, Scan next) {
            this.world = world;
            this.bounds = bounds;
            this.next = next;
            pending = world.getEntitiesWithinAABB(Entity.class, bounds);
        }

        private Set<EntityAPI<?, ?>> entities(boolean hostileOnly) {
            if (pending == null || (hostileOnly && hostilesAdded)) return candidates;
            for (Entity entity : pending) {
                if (entity.isDead) continue;
                if (hostileOnly && !(entity instanceof IMob)) continue;
                if (hostilesAdded && entity instanceof IMob) continue;
                candidates.add(WrapperHelper.wrapEntity(entity));
            }
            if (hostileOnly) hostilesAdded = true;
            else pending = null;
            return candidates;
        }
    }
}
