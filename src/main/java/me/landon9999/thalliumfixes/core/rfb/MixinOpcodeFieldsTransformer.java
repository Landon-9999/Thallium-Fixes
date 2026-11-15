package me.landon9999.thalliumfixes.core.rfb;

import java.util.jar.Manifest;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TryCatchBlockNode;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;

public final class MixinOpcodeFieldsTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/Mixin Opcode Fields");
    private static final String TARGET = "org.spongepowered.asm.util.Bytecode";
    private static final String OPCODES = "org/objectweb/asm/Opcodes";
    private static final String REDIRECTOR =
            "com/gtnewhorizons/retrofuturabootstrap/asm/UnsafeReflectionRedirector";
    private static final String CACHE = "thalliumfixes$opcodeFields";
    private static final String FIELDS = "[Ljava/lang/reflect/Field;";

    @Override
    public String id() {
        return "mixin-opcode-fields";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
            ClassNodeHandle handle) {
        return TARGET.equals(name) && handle.isPresent() && ThalliumFixesConfig.enabled("memory");
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
            ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null) {
            LOG.warn("Cannot optimize Mixin opcode fields: missing class data");
            return;
        }
        MethodNode lookup = null;
        MethodNode initializer = null;
        for (FieldNode field : node.fields) {
            if (CACHE.equals(field.name)) {
                LOG.debug("Mixin opcode field cache is already present in {}", name);
                return;
            }
        }
        for (MethodNode method : node.methods) {
            if ("getOpcodeName".equals(method.name) && "(ILjava/lang/String;I)Ljava/lang/String;".equals(method.desc)
                    && (method.access & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC))
                            == (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) {
                lookup = method;
            }
            if ("<clinit>".equals(method.name) && "()V".equals(method.desc)) {
                initializer = method;
            }
        }
        int matches = 0;
        if (lookup != null) {
            for (AbstractInsnNode instruction = lookup.instructions.getFirst(); instruction != null;
                    instruction = instruction.getNext()) {
                if (isOpcodeFieldsLookup(instruction)) matches++;
            }
        }
        if (matches == 0) {
            LOG.warn("Cannot optimize Mixin opcode fields: unsupported lookup in {}", name);
            return;
        }

        for (AbstractInsnNode instruction = lookup.instructions.getFirst(); instruction != null;) {
            AbstractInsnNode next = instruction.getNext();
            if (isOpcodeFieldsLookup(instruction)) {
                MethodInsnNode original = (MethodInsnNode) instruction;
                LabelNode available = new LabelNode();
                InsnList read = new InsnList();
                read.add(new FieldInsnNode(Opcodes.GETSTATIC, node.name, CACHE, FIELDS));
                read.add(new InsnNode(Opcodes.DUP));
                read.add(new JumpInsnNode(Opcodes.IFNONNULL, available));
                read.add(new InsnNode(Opcodes.POP));
                read.add(new LdcInsnNode(Type.getObjectType(OPCODES)));
                read.add(new MethodInsnNode(original.getOpcode(), original.owner, original.name, original.desc,
                        original.itf));
                read.add(available);
                lookup.instructions.remove(previousInstruction(instruction));
                lookup.instructions.insertBefore(instruction, read);
                lookup.instructions.remove(instruction);
            }
            instruction = next;
        }
        node.fields.add(new FieldNode(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC | Opcodes.ACC_FINAL | Opcodes.ACC_SYNTHETIC,
                CACHE, FIELDS, null, null));
        if (initializer == null) {
            initializer = new MethodNode(Opcodes.ACC_STATIC, "<clinit>", "()V", null, null);
            initializer.instructions.add(new InsnNode(Opcodes.RETURN));
            node.methods.add(initializer);
        }

        LabelNode start = new LabelNode();
        LabelNode end = new LabelNode();
        LabelNode handler = new LabelNode();
        LabelNode ready = new LabelNode();
        InsnList cache = new InsnList();
        cache.add(start);
        cache.add(new LdcInsnNode(Type.getObjectType(OPCODES)));
        cache.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/Class", "getDeclaredFields", "()" + FIELDS,
                false));
        cache.add(end);
        cache.add(new JumpInsnNode(Opcodes.GOTO, ready));
        cache.add(handler);
        cache.add(new InsnNode(Opcodes.POP));
        cache.add(new InsnNode(Opcodes.ACONST_NULL));
        cache.add(ready);
        cache.add(new FieldInsnNode(Opcodes.PUTSTATIC, node.name, CACHE, FIELDS));
        initializer.instructions.insert(cache);
        initializer.tryCatchBlocks.add(0, new TryCatchBlockNode(start, end, handler, "java/lang/Exception"));
        handle.computeFrames();
    }

    private static boolean isOpcodeFieldsLookup(AbstractInsnNode instruction) {
        if (!(instruction instanceof MethodInsnNode)) return false;
        MethodInsnNode call = (MethodInsnNode) instruction;
        if (!"getDeclaredFields".equals(call.name) || call.itf) return false;
        boolean original = call.getOpcode() == Opcodes.INVOKEVIRTUAL && "java/lang/Class".equals(call.owner)
                && ("()" + FIELDS).equals(call.desc);
        boolean redirected = call.getOpcode() == Opcodes.INVOKESTATIC && REDIRECTOR.equals(call.owner)
                && ("(Ljava/lang/Class;)" + FIELDS).equals(call.desc);
        if (!original && !redirected) return false;
        AbstractInsnNode previous = previousInstruction(call);
        return previous instanceof LdcInsnNode
                && Type.getObjectType(OPCODES).equals(((LdcInsnNode) previous).cst);
    }

    private static AbstractInsnNode previousInstruction(AbstractInsnNode instruction) {
        do {
            instruction = instruction.getPrevious();
        } while (instruction != null && instruction.getOpcode() < 0);
        return instruction;
    }
}
