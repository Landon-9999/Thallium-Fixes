package me.landon9999.thalliumfixes.mixin.compat.zenutils;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import youyihj.zenutils.impl.member.ClassData;

@Pseudo
@Mixin(targets = "youyihj.zenutils.impl.member.bytecode.BytecodeClassData", remap = false)
public abstract class BytecodeClassDataMixin {
    @Shadow @Final private ClassNode classNode;

    @WrapMethod(method = "superClass", remap = false)
    private ClassData thalliumfixes$allowRootClass(Operation<ClassData> original) {
        return classNode.superName == null ? null : original.call();
    }
}
