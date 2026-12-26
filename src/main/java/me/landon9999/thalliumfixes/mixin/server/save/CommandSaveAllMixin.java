package me.landon9999.thalliumfixes.mixin.server.save;

import me.landon9999.thalliumfixes.server.save.SaveEvents;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.server.CommandSaveAll;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CommandSaveAll.class)
public abstract class CommandSaveAllMixin {
    @Inject(method = "execute", at = @At(value = "INVOKE", ordinal = 2,
            target = "Lnet/minecraft/command/ICommandSender;sendMessage(Lnet/minecraft/util/text/ITextComponent;)V"))
    private void thalliumFixes$checkFlush(MinecraftServer server, ICommandSender sender, String[] args, CallbackInfo ci)
            throws CommandException {
        SaveEvents.checkSaves(server, false);
    }
}
