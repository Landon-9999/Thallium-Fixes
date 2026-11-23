package me.landon9999.thalliumfixes.client.totf;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

@Mod.EventBusSubscriber(modid = "thalliumfixes", value = Side.CLIENT)
public final class GnossicAttackIndex {
    private static final Map<World, Set<Entity>> ATTACKERS = new IdentityHashMap<>();

    private GnossicAttackIndex() {}

    public static void update(Entity entity, boolean attacking) {
        World world = entity.world;
        if (attacking) {
            ATTACKERS.computeIfAbsent(world, ignored -> Collections.newSetFromMap(new IdentityHashMap<>())).add(entity);
        } else {
            Set<Entity> attackers = ATTACKERS.get(world);
            if (attackers != null && attackers.remove(entity) && attackers.isEmpty()) ATTACKERS.remove(world);
        }
    }

    public static Iterator<Entity> attackers(World world) {
        Set<Entity> attackers = ATTACKERS.get(world);
        return attackers == null ? Collections.emptyIterator() : attackers.iterator();
    }

    @SubscribeEvent
    public static void onUnload(WorldEvent.Unload event) {
        if (event.getWorld().isRemote) ATTACKERS.remove(event.getWorld());
    }
}
