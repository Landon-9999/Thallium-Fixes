package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;
import java.util.jar.Manifest;

public final class ToolFactoryLookupTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/ToolFactory Lookup");
    private static final String TARGET = "io/github/toolfactory/jvm/function/catalog/ConsulterSupplier$ForJava17";
    private static final String TARGET_NAME = TARGET.replace('/', '.');

    @Override
    public String id() {
        return "toolfactory-lookup-layout";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
                                        ClassNodeHandle handle) {
        return TARGET_NAME.equals(name) && handle.isPresent() && ThalliumFixesConfig.enabled("compatibility");
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
                               ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null || !TARGET.equals(node.name)) return;
        for (MethodNode method : node.methods) {
            if (!"<init>".equals(method.name) || !"(Ljava/util/Map;)V".equals(method.desc)) continue;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
                 instruction = instruction.getNext()) {
                if (!(instruction instanceof MethodInsnNode)) continue;
                MethodInsnNode provider = (MethodInsnNode) instruction;
                if (provider.getOpcode() != Opcodes.INVOKESTATIC
                        || !"io/github/toolfactory/jvm/Info$Provider".equals(provider.owner)
                        || !"getInfoInstance".equals(provider.name)
                        || !"()Lio/github/toolfactory/jvm/Info;".equals(provider.desc)) continue;
                AbstractInsnNode bitness = next(provider);
                AbstractInsnNode branch = next(bitness);
                AbstractInsnNode wideOffset = next(branch);
                AbstractInsnNode end = next(wideOffset);
                AbstractInsnNode narrowOffset = next(end);
                AbstractInsnNode store = next(narrowOffset);
                if (!(bitness instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) bitness;
                if (call.getOpcode() != Opcodes.INVOKEINTERFACE
                        || !"io/github/toolfactory/jvm/Info".equals(call.owner)
                        || !"is64Bit".equals(call.name) || !"()Z".equals(call.desc)
                        || !(branch instanceof JumpInsnNode) || branch.getOpcode() != Opcodes.IFEQ
                        || !isOffset(wideOffset, 12L)
                        || !(end instanceof JumpInsnNode) || end.getOpcode() != Opcodes.GOTO
                        || !isOffset(narrowOffset, 8L)
                        || next(((JumpInsnNode) branch).label) != narrowOffset
                        || next(((JumpInsnNode) end).label) != store
                        || store == null || store.getOpcode() != Opcodes.LSTORE) continue;
                long offset = allowedModesOffset();
                method.instructions.insertBefore(provider, new LdcInsnNode(offset));
                method.instructions.remove(provider);
                method.instructions.remove(bitness);
                method.instructions.remove(branch);
                method.instructions.remove(wideOffset);
                method.instructions.remove(end);
                method.instructions.remove(narrowOffset);
                handle.markDirty();
                handle.computeFrames();
                LOG.info("Using JVM-reported Lookup.allowedModes offset {}", offset);
                return;
            }
        }
    }

    private static long allowedModesOffset() {
        try {
            Class<?> type = Class.forName("jdk.internal.misc.Unsafe");
            Method getUnsafe = type.getMethod("getUnsafe");
            Method fieldOffset = type.getMethod("objectFieldOffset", Class.class, String.class);
            getUnsafe.setAccessible(true);
            fieldOffset.setAccessible(true);
            return (Long) fieldOffset.invoke(getUnsafe.invoke(null), MethodHandles.Lookup.class, "allowedModes");
        } catch (ReflectiveOperationException | RuntimeException e) {
            throw new IllegalStateException("Cannot resolve Lookup.allowedModes offset; refusing an unsafe write", e);
        }
    }

    private static boolean isOffset(AbstractInsnNode instruction, long offset) {
        return instruction instanceof LdcInsnNode && Long.valueOf(offset).equals(((LdcInsnNode) instruction).cst);
    }

    private static AbstractInsnNode next(AbstractInsnNode instruction) {
        if (instruction == null) return null;
        do {
            instruction = instruction.getNext();
        } while (instruction != null && instruction.getOpcode() < 0);
        return instruction;
    }
}
