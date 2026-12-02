package me.landon9999.thalliumfixes.mixin.server.villager;

import net.minecraft.entity.monster.EntityZombieVillager;
import net.minecraftforge.fml.common.registry.VillagerRegistry;
import net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerProfession;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = VillagerRegistry.class, remap = false)
public abstract class VillagerRegistryMixin {
    @Redirect(
            method = "onSetProfession(Lnet/minecraft/entity/monster/EntityZombieVillager;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityZombieVillager;getForgeProfession()Lnet/minecraftforge/fml/common/registry/VillagerRegistry$VillagerProfession;"))
    private static VillagerProfession thalliumFixes$rawProfession(EntityZombieVillager entity) {
        return ((EntityZombieVillagerAccessor) entity).thalliumFixes$profession();
    }
}
