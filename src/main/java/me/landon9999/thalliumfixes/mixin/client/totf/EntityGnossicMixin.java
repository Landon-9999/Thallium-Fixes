package me.landon9999.thalliumfixes.mixin.client.totf;

import me.landon9999.thalliumfixes.client.totf.GnossicAttackIndex;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.windanesz.tracesofthefallen.entity.living.EntityGnossic", remap = false)
public abstract class EntityGnossicMixin extends EntityMob {
    @Shadow @Final private static DataParameter<Integer> ATTACK_STATE;
    @Shadow public abstract int getAttackState();

    protected EntityGnossicMixin(World world) {
        super(world);
    }

    @Override
    public void onAddedToWorld() {
        super.onAddedToWorld();
        if (world.isRemote && getAttackState() > 0) GnossicAttackIndex.update(this, true);
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (world.isRemote && isAddedToWorld() && ATTACK_STATE.equals(key)) {
            GnossicAttackIndex.update(this, getAttackState() > 0);
        }
    }

    @Override
    public void onRemovedFromWorld() {
        super.onRemovedFromWorld();
        if (world.isRemote) GnossicAttackIndex.update(this, false);
    }
}
