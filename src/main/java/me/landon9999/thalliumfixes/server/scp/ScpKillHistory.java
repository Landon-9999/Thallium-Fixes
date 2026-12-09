package me.landon9999.thalliumfixes.server.scp;

import alexiy.secure.contain.protect.capability.killedentities.EntityStorage;
import alexiy.secure.contain.protect.capability.killedentities.IKilledEntitiesCapability;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ScpKillHistory {
    private static final int LIMIT = 64;

    private ScpKillHistory() {}

    public static void record(IKilledEntitiesCapability history, EntityLivingBase victim, Entity killer) {
        if (killer instanceof FakePlayer) return;
        history.addEntity(victim);
        List<EntityStorage> records = history.getStoredEntities();
        if (records.size() > LIMIT) records.remove(0);
    }

    public static void restore(List<EntityStorage> records, NBTTagList saved) {
        records.clear();
        if (saved.isEmpty()) return;
        Map<String, EntityEntry> entries = new HashMap<>();
        for (EntityEntry entry : ForgeRegistries.ENTITIES) entries.putIfAbsent(entry.getName(), entry);
        for (int i = saved.tagCount() - 1; i >= 0 && records.size() < LIMIT; i--) {
            NBTTagCompound tag = saved.getCompoundTagAt(i);
            EntityEntry entry = entries.get(tag.getString("EntityEntryName"));
            if (entry != null) records.add(new EntityStorage(entry, tag));
        }
        Collections.reverse(records);
    }
}
