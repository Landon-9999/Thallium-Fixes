package me.landon9999.thalliumfixes.mixin.compat.scp;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "alexiy.secure.contain.protect.capability.killedentities.KilledEntitiesProvider$Storage", remap = false)
public abstract class KilledEntitiesStorageMixin {
    @Redirect(method = "writeNBT(Lnet/minecraftforge/common/capabilities/Capability;"
            + "Lalexiy/secure/contain/protect/capability/killedentities/IKilledEntitiesCapability;"
            + "Lnet/minecraft/util/EnumFacing;)Lnet/minecraft/nbt/NBTBase;", remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/NBTTagCompound;setString(Ljava/lang/String;Ljava/lang/String;)V",
                    remap = true), require = 1, allow = 1)
    void thalliumfixes$writeChangedName(NBTTagCompound entry, String key, String name) {
        NBTBase current = entry.getTag(key);
        if (!(current instanceof NBTTagString) || !((NBTTagString) current).getString().equals(name)) {
            entry.setString(key, name);
        }
    }
}
