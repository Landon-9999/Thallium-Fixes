package me.landon9999.thalliumfixes.mixin.server.villager;

import net.minecraft.entity.monster.EntityZombieVillager;
import net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityZombieVillager.class)
public interface EntityZombieVillagerAccessor {
    @Accessor(value = "prof", remap = false)
    VillagerProfession thalliumFixes$profession();
}
