package me.landon9999.thalliumfixes.mixin.compat.scp.history;

import alexiy.secure.contain.protect.capability.killedentities.IKilledEntitiesCapability;
import me.landon9999.thalliumfixes.server.scp.ScpKillHistory;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "alexiy.secure.contain.protect.capability.killedentities.KilledEntitiesProvider$Storage", remap = false)
public abstract class KillHistoryLoadMixin {
    @Inject(method = "readNBT(Lnet/minecraftforge/common/capabilities/Capability;"
            + "Lalexiy/secure/contain/protect/capability/killedentities/IKilledEntitiesCapability;"
            + "Lnet/minecraft/util/EnumFacing;Lnet/minecraft/nbt/NBTBase;)V", at = @At("HEAD"), cancellable = true)
    private void thalliumfixes$loadHistory(Capability<?> capability, IKilledEntitiesCapability history, EnumFacing side,
            NBTBase data, CallbackInfo ci) {
        ScpKillHistory.restore(history.getStoredEntities(), ((NBTTagCompound) data).getTagList("Entities", 10));
        ci.cancel();
    }
}
