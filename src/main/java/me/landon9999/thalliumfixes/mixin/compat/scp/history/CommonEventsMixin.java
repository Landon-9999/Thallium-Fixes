package me.landon9999.thalliumfixes.mixin.compat.scp.history;

import alexiy.secure.contain.protect.capability.killedentities.IKilledEntitiesCapability;
import me.landon9999.thalliumfixes.server.scp.ScpKillHistory;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "alexiy.secure.contain.protect.events.CommonEvents", remap = false)
public abstract class CommonEventsMixin {
    @Redirect(method = "livingDeath", at = @At(value = "INVOKE", target =
            "Lalexiy/secure/contain/protect/capability/killedentities/IKilledEntitiesCapability;addEntity(Lnet/minecraft/entity/EntityLivingBase;)V"),
            require = 1, allow = 1)
    private static void thalliumfixes$recordKill(IKilledEntitiesCapability history, EntityLivingBase victim, LivingDeathEvent event) {
        ScpKillHistory.record(history, victim, event.getSource().getTrueSource());
    }
}
