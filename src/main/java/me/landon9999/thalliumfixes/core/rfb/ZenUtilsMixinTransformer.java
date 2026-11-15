package me.landon9999.thalliumfixes.core.rfb;

import java.util.List;
import java.util.jar.Manifest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;

public final class ZenUtilsMixinTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/ZenUtils Mixin Access");
    private static final String TARGET = "youyihj.zenutils.impl.zenscript.mixin.ZenMixin";
    private static final String TRANSFORMER = "org/spongepowered/asm/mixin/transformer/MixinTransformer";
    private static final String PROCESSOR = "org/spongepowered/asm/mixin/transformer/MixinProcessor";
    private static final String ENVIRONMENT = "org/spongepowered/asm/mixin/MixinEnvironment";
    private static final Type TRANSFORMER_TYPE = Type.getObjectType(TRANSFORMER);
    private static final String REFLECTION_REDIRECTOR =
            "com/gtnewhorizons/retrofuturabootstrap/asm/UnsafeReflectionRedirector";

    @Override
    public String id() {
        return "zenutils-mixin-access";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
            ClassNodeHandle handle) {
        return TARGET.equals(name) && handle.isPresent() && ThalliumFixesConfig.enabled("compatibility");
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
            ClassNodeHandle handle) {
        if (!TARGET.equals(name) || !handle.isPresent()) return;
        ClassNode node = handle.getNode();
        MethodNode load = null;
        if (node != null && TARGET.replace('.', '/').equals(node.name)) {
            for (MethodNode method : node.methods) {
                if ("load".equals(method.name) && "()V".equals(method.desc)
                        && (method.access & Opcodes.ACC_STATIC) != 0) {
                    if (load != null) {
                        LOG.warn("Cannot repair ZenUtils Mixin access: duplicate load method");
                        return;
                    }
                    load = method;
                }
            }
        }
        AbstractInsnNode literal = null;
        AbstractInsnNode field = null;
        AbstractInsnNode cast = null;
        int concreteReferences = 0;
        if (load != null) {
            for (AbstractInsnNode instruction = load.instructions.getFirst(); instruction != null;
                    instruction = instruction.getNext()) {
                if (instruction instanceof LdcInsnNode
                        && TRANSFORMER_TYPE.equals(((LdcInsnNode) instruction).cst)) {
                    literal = instruction;
                    concreteReferences++;
                } else if (instruction instanceof FieldInsnNode
                        && ("L" + TRANSFORMER + ";").equals(((FieldInsnNode) instruction).desc)) {
                    field = instruction;
                    concreteReferences++;
                } else if (instruction instanceof TypeInsnNode && PROCESSOR.equals(((TypeInsnNode) instruction).desc)) {
                    cast = instruction;
                    concreteReferences++;
                }
            }
        }
        if (concreteReferences != 3 || !supported(literal, field, cast)) {
            LOG.warn("Cannot repair ZenUtils Mixin access: unsupported ZenMixin.load bytecode; leaving it unchanged");
            return;
        }
        InsnList transformerClass = activeTransformer();
        transformerClass.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/Object", "getClass",
                "()Ljava/lang/Class;", false));
        load.instructions.insertBefore(literal, transformerClass);
        load.instructions.remove(literal);
        load.instructions.insertBefore(field, activeTransformer());
        load.instructions.remove(field);
        ((TypeInsnNode) cast).desc = "java/lang/Object";
        for (AbstractInsnNode instruction = load.instructions.getFirst(); instruction != null;
                instruction = instruction.getNext()) {
            if (instruction instanceof FrameNode) {
                FrameNode frame = (FrameNode) instruction;
                replaceProcessor(frame.local);
                replaceProcessor(frame.stack);
            }
        }
        handle.markDirty();
    }

    private static boolean supported(AbstractInsnNode literal, AbstractInsnNode field, AbstractInsnNode cast) {
        if (literal == null || field == null || cast == null) return false;
        AbstractInsnNode cursor = next(literal);
        if (!constant(cursor, "processor")) return false;
        cursor = next(cursor);
        if (!call(cursor, "java/lang/Class", "getDeclaredField", "(Ljava/lang/String;)Ljava/lang/reflect/Field;")
                && !redirectedFieldLookup(cursor)) return false;
        cursor = next(cursor);
        if (!(cursor instanceof VarInsnNode) || cursor.getOpcode() != Opcodes.ASTORE) return false;
        int fieldLocal = ((VarInsnNode) cursor).var;
        cursor = next(cursor);
        if (!variable(cursor, Opcodes.ALOAD, fieldLocal)) return false;
        cursor = next(cursor);
        if (cursor == null || cursor.getOpcode() != Opcodes.ICONST_1) return false;
        cursor = next(cursor);
        if (!call(cursor, "java/lang/reflect/Field", "setAccessible", "(Z)V")) return false;
        cursor = next(cursor);
        if (!variable(cursor, Opcodes.ALOAD, fieldLocal) || next(cursor) != field) return false;
        FieldInsnNode access = (FieldInsnNode) field;
        if (access.getOpcode() != Opcodes.GETSTATIC || !"org/spongepowered/asm/mixin/transformer/Proxy".equals(access.owner)
                || !"transformer".equals(access.name)) return false;
        cursor = next(field);
        if (!call(cursor, "java/lang/reflect/Field", "get", "(Ljava/lang/Object;)Ljava/lang/Object;")
                || next(cursor) != cast || cast.getOpcode() != Opcodes.CHECKCAST) return false;
        cursor = next(cast);
        if (!(cursor instanceof VarInsnNode) || cursor.getOpcode() != Opcodes.ASTORE) return false;
        int processorLocal = ((VarInsnNode) cursor).var;
        if (processorLocal == fieldLocal) return false;
        cursor = next(cursor);
        if (!variable(cursor, Opcodes.ALOAD, processorLocal)) return false;
        cursor = next(cursor);
        if (!call(cursor, "java/lang/Object", "getClass", "()Ljava/lang/Class;")) return false;
        return constant(next(cursor), "select");
    }

    private static InsnList activeTransformer() {
        InsnList instructions = new InsnList();
        instructions.add(new MethodInsnNode(Opcodes.INVOKESTATIC, ENVIRONMENT, "getCurrentEnvironment",
                "()L" + ENVIRONMENT + ";", false));
        instructions.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, ENVIRONMENT, "getActiveTransformer",
                "()Ljava/lang/Object;", false));
        return instructions;
    }

    private static void replaceProcessor(List<Object> values) {
        if (values == null) return;
        for (int i = 0; i < values.size(); i++) {
            if (PROCESSOR.equals(values.get(i))) values.set(i, "java/lang/Object");
        }
    }

    private static boolean constant(AbstractInsnNode instruction, String value) {
        return instruction instanceof LdcInsnNode && value.equals(((LdcInsnNode) instruction).cst);
    }

    private static boolean redirectedFieldLookup(AbstractInsnNode instruction) {
        if (!(instruction instanceof MethodInsnNode)) return false;
        MethodInsnNode call = (MethodInsnNode) instruction;
        return call.getOpcode() == Opcodes.INVOKESTATIC && !call.itf && REFLECTION_REDIRECTOR.equals(call.owner)
                && "getDeclaredField".equals(call.name)
                && "(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/reflect/Field;".equals(call.desc);
    }

    private static boolean call(AbstractInsnNode instruction, String owner, String name, String descriptor) {
        if (!(instruction instanceof MethodInsnNode)) return false;
        MethodInsnNode call = (MethodInsnNode) instruction;
        return call.getOpcode() == Opcodes.INVOKEVIRTUAL && !call.itf && owner.equals(call.owner)
                && name.equals(call.name) && descriptor.equals(call.desc);
    }

    private static boolean variable(AbstractInsnNode instruction, int opcode, int local) {
        return instruction instanceof VarInsnNode && instruction.getOpcode() == opcode
                && ((VarInsnNode) instruction).var == local;
    }

    private static AbstractInsnNode next(AbstractInsnNode instruction) {
        do {
            instruction = instruction.getNext();
        } while (instruction != null && instruction.getOpcode() < 0);
        return instruction;
    }
}
