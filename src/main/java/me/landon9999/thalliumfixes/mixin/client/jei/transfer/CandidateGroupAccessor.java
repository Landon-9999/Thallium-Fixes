package me.landon9999.thalliumfixes.mixin.client.jei.transfer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Pseudo
@Mixin(targets = "mezz.jei.startup.StackHelper$CandidateGroup", remap = false)
public interface CandidateGroupAccessor {
    @Accessor("requiredCount")
    int thalliumfixes$getRequiredCount();

    @Accessor("slotIndexes")
    List<Integer> thalliumfixes$getSlotIndexes();
}
