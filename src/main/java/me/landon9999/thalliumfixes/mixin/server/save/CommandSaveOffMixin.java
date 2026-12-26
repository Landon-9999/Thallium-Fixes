package me.landon9999.thalliumfixes.mixin.server.save;

import me.landon9999.thalliumfixes.server.save.SaveEvents;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.server.CommandSaveOff;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CommandSaveOff.class)
public abstract class CommandSaveOffMixin {
    @Inject(method = "execute", at = @At("HEAD"))
    private void thalliumFixes$drainPendingSaves(MinecraftServer server, ICommandSender sender, String[] args, CallbackInfo ci)
            throws CommandException {
        SaveEvents.checkSaves(server, true);
    }
}
