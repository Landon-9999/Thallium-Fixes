package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.*;

import java.util.ArrayList;
import java.util.List;
import java.util.jar.Manifest;

import static org.objectweb.asm.Opcodes.*;

public final class PropertyDefaultsTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/Property Defaults");
    private static final String PROPERTY = "net/minecraftforge/common/config/Property";
    private static final String CONSTRUCTOR = "(Ljava/lang/String;[Ljava/lang/String;"
            + "Lnet/minecraftforge/common/config/Property$Type;Z[Ljava/lang/String;"
            + "[Ljava/lang/String;Ljava/lang/String;)V";
    private static final String BUILDER = "java/lang/StringBuilder";
    private static final String APPEND_STRING = "(Ljava/lang/String;)Ljava/lang/StringBuilder;";

    @Override
    public String id() {
        return "property-defaults";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                                        String name, ClassNodeHandle handle) {
        return "net.minecraftforge.common.config.Property".equals(name) && handle.isPresent()
                && ThalliumFixesConfig.enabled("memory");
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                               String name, ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null || !PROPERTY.equals(node.name)) {
            LOG.warn("Cannot optimize Forge Property defaults: missing or unexpected class data");
            return;
        }
        MethodNode constructor = null;
        for (MethodNode method : node.methods) {
            if ("<init>".equals(method.name) && CONSTRUCTOR.equals(method.desc)) {
                constructor = method;
                break;
            }
        }
        if (constructor == null) {
            LOG.warn("Cannot optimize Forge Property defaults: expected list constructor is missing");
            return;
        }
        List<AbstractInsnNode> instructions = new ArrayList<>();
        for (AbstractInsnNode instruction = constructor.instructions.getFirst(); instruction != null;
                instruction = instruction.getNext()) {
            if (instruction.getOpcode() >= 0) instructions.add(instruction);
        }
        AbstractInsnNode[] pattern = originalDefaults().toArray();
        List<AbstractInsnNode> expected = new ArrayList<>();
        for (AbstractInsnNode instruction : pattern) {
            if (instruction.getOpcode() >= 0) expected.add(instruction);
        }
        int match = -1;
        for (int start = 0; start <= instructions.size() - expected.size(); start++) {
            if (matches(instructions, start, expected)) {
                if (match != -1) {
                    LOG.warn("Cannot optimize Forge Property defaults: ambiguous constructor instruction shape");
                    return;
                }
                match = start;
            }
        }
        if (match < 0 || !hasIsolatedControlFlow(constructor, instructions, match, expected.size())) {
            LOG.warn("Cannot optimize Forge Property defaults: unsupported list constructor instruction shape");
            return;
        }
        int builder = constructor.maxLocals;
        constructor.instructions.insert(instructions.get(match + 2), linearDefaults(builder, builder + 1));
        for (int index = match + 3; index < match + expected.size(); index++) {
            constructor.instructions.remove(instructions.get(index));
        }
        for (AbstractInsnNode instruction = constructor.instructions.getFirst(); instruction != null;) {
            AbstractInsnNode next = instruction.getNext();
            if (instruction instanceof FrameNode) constructor.instructions.remove(instruction);
            instruction = next;
        }
        constructor.maxLocals = builder + 2;
        handle.computeFrames();
        handle.computeMaxs();
        LOG.debug("Optimized Forge Property list default formatting");
    }

    private static boolean hasIsolatedControlFlow(MethodNode constructor, List<AbstractInsnNode> instructions,
                                                  int start, int length) {
        if (!constructor.tryCatchBlocks.isEmpty()) return false;
        for (int index = 0; index < instructions.size(); index++) {
            if (index >= start && index < start + length) continue;
            AbstractInsnNode instruction = instructions.get(index);
            if (instruction instanceof JumpInsnNode || instruction instanceof TableSwitchInsnNode
                    || instruction instanceof LookupSwitchInsnNode) return false;
        }
        return true;
    }

    private static boolean matches(List<AbstractInsnNode> instructions, int start, List<AbstractInsnNode> expected) {
        for (int index = 0; index < expected.size(); index++) {
            AbstractInsnNode actual = instructions.get(start + index);
            AbstractInsnNode wanted = expected.get(index);
            if (actual.getOpcode() != wanted.getOpcode() || actual.getType() != wanted.getType()) return false;
            if (wanted instanceof VarInsnNode) {
                if (((VarInsnNode) actual).var != ((VarInsnNode) wanted).var) return false;
            } else if (wanted instanceof FieldInsnNode) {
                FieldInsnNode a = (FieldInsnNode) actual;
                FieldInsnNode b = (FieldInsnNode) wanted;
                if (!a.owner.equals(b.owner) || !a.name.equals(b.name) || !a.desc.equals(b.desc)) return false;
            } else if (wanted instanceof MethodInsnNode) {
                MethodInsnNode a = (MethodInsnNode) actual;
                MethodInsnNode b = (MethodInsnNode) wanted;
                if (!a.owner.equals(b.owner) || !a.name.equals(b.name) || !a.desc.equals(b.desc)
                        || a.itf != b.itf) return false;
            } else if (wanted instanceof TypeInsnNode) {
                if (!((TypeInsnNode) actual).desc.equals(((TypeInsnNode) wanted).desc)) return false;
            } else if (wanted instanceof LdcInsnNode) {
                if (!((LdcInsnNode) actual).cst.equals(((LdcInsnNode) wanted).cst)) return false;
            } else if (wanted instanceof IincInsnNode) {
                IincInsnNode a = (IincInsnNode) actual;
                IincInsnNode b = (IincInsnNode) wanted;
                if (a.var != b.var || a.incr != b.incr) return false;
            } else if (wanted instanceof JumpInsnNode) {
                int target = expected.indexOf(nextInstruction(((JumpInsnNode) wanted).label));
                if (target < 0 || nextInstruction(((JumpInsnNode) actual).label)
                        != instructions.get(start + target)) return false;
            } else if (!(wanted instanceof InsnNode)) {
                return false;
            }
        }
        return true;
    }

    private static AbstractInsnNode nextInstruction(AbstractInsnNode instruction) {
        while (instruction != null && instruction.getOpcode() < 0) instruction = instruction.getNext();
        return instruction;
    }

    private static InsnList originalDefaults() {
        InsnList code = new InsnList();
        LabelNode loop = new LabelNode();
        LabelNode end = new LabelNode();
        code.add(new VarInsnNode(ALOAD, 0));
        code.add(new LdcInsnNode(""));
        code.add(new FieldInsnNode(PUTFIELD, PROPERTY, "defaultValue", "Ljava/lang/String;"));
        code.add(new VarInsnNode(ALOAD, 2));
        code.add(new VarInsnNode(ASTORE, 8));
        code.add(new VarInsnNode(ALOAD, 8));
        code.add(new InsnNode(ARRAYLENGTH));
        code.add(new VarInsnNode(ISTORE, 9));
        code.add(new InsnNode(ICONST_0));
        code.add(new VarInsnNode(ISTORE, 10));
        code.add(loop);
        code.add(new VarInsnNode(ILOAD, 10));
        code.add(new VarInsnNode(ILOAD, 9));
        code.add(new JumpInsnNode(IF_ICMPGE, end));
        code.add(new VarInsnNode(ALOAD, 8));
        code.add(new VarInsnNode(ILOAD, 10));
        code.add(new InsnNode(AALOAD));
        code.add(new VarInsnNode(ASTORE, 11));
        code.add(new TypeInsnNode(NEW, BUILDER));
        code.add(new InsnNode(DUP));
        code.add(new MethodInsnNode(INVOKESPECIAL, BUILDER, "<init>", "()V", false));
        code.add(new VarInsnNode(ALOAD, 0));
        code.add(new InsnNode(DUP_X1));
        code.add(new FieldInsnNode(GETFIELD, PROPERTY, "defaultValue", "Ljava/lang/String;"));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "append", APPEND_STRING, false));
        code.add(new LdcInsnNode(", ["));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "append", APPEND_STRING, false));
        code.add(new VarInsnNode(ALOAD, 11));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "append", APPEND_STRING, false));
        code.add(new LdcInsnNode("]"));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "append", APPEND_STRING, false));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "toString", "()Ljava/lang/String;", false));
        code.add(new FieldInsnNode(PUTFIELD, PROPERTY, "defaultValue", "Ljava/lang/String;"));
        code.add(new IincInsnNode(10, 1));
        code.add(new JumpInsnNode(GOTO, loop));
        code.add(end);
        code.add(new VarInsnNode(ALOAD, 0));
        code.add(new VarInsnNode(ALOAD, 0));
        code.add(new FieldInsnNode(GETFIELD, PROPERTY, "defaultValue", "Ljava/lang/String;"));
        code.add(new LdcInsnNode(", "));
        code.add(new LdcInsnNode(""));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, "java/lang/String", "replaceFirst",
                "(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;", false));
        code.add(new FieldInsnNode(PUTFIELD, PROPERTY, "defaultValue", "Ljava/lang/String;"));
        return code;
    }

    private static InsnList linearDefaults(int builder, int index) {
        InsnList code = new InsnList();
        LabelNode loop = new LabelNode();
        LabelNode first = new LabelNode();
        LabelNode end = new LabelNode();
        LabelNode done = new LabelNode();
        code.add(new VarInsnNode(ALOAD, 2));
        code.add(new InsnNode(ARRAYLENGTH));
        code.add(new JumpInsnNode(IFEQ, done));
        code.add(new TypeInsnNode(NEW, BUILDER));
        code.add(new InsnNode(DUP));
        code.add(new MethodInsnNode(INVOKESPECIAL, BUILDER, "<init>", "()V", false));
        code.add(new VarInsnNode(ASTORE, builder));
        code.add(new InsnNode(ICONST_0));
        code.add(new VarInsnNode(ISTORE, index));
        code.add(loop);
        code.add(new VarInsnNode(ILOAD, index));
        code.add(new VarInsnNode(ALOAD, 2));
        code.add(new InsnNode(ARRAYLENGTH));
        code.add(new JumpInsnNode(IF_ICMPGE, end));
        code.add(new VarInsnNode(ILOAD, index));
        code.add(new JumpInsnNode(IFEQ, first));
        code.add(new VarInsnNode(ALOAD, builder));
        code.add(new LdcInsnNode(", "));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "append", APPEND_STRING, false));
        code.add(new InsnNode(POP));
        code.add(first);
        code.add(new VarInsnNode(ALOAD, builder));
        code.add(new IntInsnNode(BIPUSH, '['));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "append", "(C)Ljava/lang/StringBuilder;", false));
        code.add(new VarInsnNode(ALOAD, 2));
        code.add(new VarInsnNode(ILOAD, index));
        code.add(new InsnNode(AALOAD));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "append", APPEND_STRING, false));
        code.add(new IntInsnNode(BIPUSH, ']'));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "append", "(C)Ljava/lang/StringBuilder;", false));
        code.add(new InsnNode(POP));
        code.add(new IincInsnNode(index, 1));
        code.add(new JumpInsnNode(GOTO, loop));
        code.add(end);
        code.add(new VarInsnNode(ALOAD, 0));
        code.add(new VarInsnNode(ALOAD, builder));
        code.add(new MethodInsnNode(INVOKEVIRTUAL, BUILDER, "toString", "()Ljava/lang/String;", false));
        code.add(new FieldInsnNode(PUTFIELD, PROPERTY, "defaultValue", "Ljava/lang/String;"));
        code.add(done);
        return code;
    }
}
