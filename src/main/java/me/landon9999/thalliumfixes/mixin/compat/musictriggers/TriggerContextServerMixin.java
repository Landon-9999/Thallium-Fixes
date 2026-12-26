package me.landon9999.thalliumfixes.mixin.compat.musictriggers;

import me.landon9999.thalliumfixes.compat.musictriggers.MobScans;
import mods.thecomputerizer.musictriggers.api.data.channel.ChannelAPI;
import mods.thecomputerizer.musictriggers.api.data.trigger.ResourceContext;
import mods.thecomputerizer.musictriggers.api.data.trigger.TriggerContext;
import mods.thecomputerizer.musictriggers.api.data.trigger.holder.TriggerMob;
import mods.thecomputerizer.musictriggers.api.server.TriggerContextServer;
import mods.thecomputerizer.theimpossiblelibrary.api.common.entity.EntityAPI;
import mods.thecomputerizer.theimpossiblelibrary.api.shapes.Box;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

@Mixin(value = TriggerContextServer.class, remap = false)
public abstract class TriggerContextServerMixin extends TriggerContext implements MobScans.Owner {
    @Unique private MobScans thalliumfixes$scans;

    protected TriggerContextServerMixin(ChannelAPI channel, String name) {
        super(channel, name);
    }

    @Override
    public MobScans thalliumfixes$swapScans(MobScans scans) {
        MobScans previous = thalliumfixes$scans;
        thalliumfixes$scans = scans;
        return previous;
    }

    @Inject(method = "getEntitiesAround(Lmods/thecomputerizer/musictriggers/api/data/trigger/holder/TriggerMob;)Ljava/util/Set;",
            at = @At("HEAD"), cancellable = true)
    private void thalliumfixes$reuseScan(TriggerMob trigger, CallbackInfoReturnable<Set<EntityAPI<?, ?>>> cir) {
        if (thalliumfixes$scans == null || !hasBoth() || !((TriggerMobAccessor) trigger).thalliumfixes$getCachedEntities().isEmpty()) return;
        Box box = getBox(trigger.getParameterAsInt("detection_range"), trigger.getParameterAsFloat("detection_y_ratio"));
        ResourceContext matcher = trigger.getResourceCtx();
        boolean hostileOnly = matcher != null && matcher.getResourcesMatchers().contains("MOB");
        cir.setReturnValue(thalliumfixes$scans.entities((World) world.getWrapped(), box, hostileOnly));
    }

    @Redirect(method = "checkEntityName", at = @At(value = "INVOKE",
            target = "Lmods/thecomputerizer/theimpossiblelibrary/api/common/entity/EntityAPI;getName()Ljava/lang/String;"))
    private String thalliumfixes$skipUnusedName(EntityAPI<?, ?> entity, ResourceContext context, EntityAPI<?, ?> candidate) {
        ResourceContextAccessor matcher = (ResourceContextAccessor) context;
        if (matcher.thalliumfixes$isDefaultDisplay() && !matcher.thalliumfixes$isDefaultResource()) return null;
        return entity.getName();
    }
}
