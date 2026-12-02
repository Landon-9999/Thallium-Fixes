package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.jar.Manifest;

public final class LibrarianLibGsonTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/LibrarianLib Gson");
    private static final String TARGET = "com.teamwizardry.librarianlib.features.saving.FieldTypeKt";

    @Override
    public String id() {
        return "librarianlib-gson-selection";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
                                        ClassNodeHandle handle) {
        return TARGET.equals(name) && handle.isPresent() && ThalliumFixesConfig.enabled("compatibility");
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
                               ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null) return;
        for (MethodNode method : node.methods) {
            if (!"<clinit>".equals(method.name) || !"()V".equals(method.desc)) continue;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
                 instruction = instruction.getNext()) {
                if (!(instruction instanceof FieldInsnNode) || instruction.getOpcode() != Opcodes.GETSTATIC) continue;
                FieldInsnNode field = (FieldInsnNode) instruction;
                if (!"org/apache/commons/lang3/SystemUtils".equals(field.owner)
                        || !"IS_JAVA_1_8".equals(field.name) || !"Z".equals(field.desc)) continue;
                AbstractInsnNode branch = instruction.getNext();
                while (branch != null && branch.getOpcode() < 0) branch = branch.getNext();
                if (!(branch instanceof JumpInsnNode) || branch.getOpcode() != Opcodes.IFEQ) continue;
                InsnList availability = new InsnList();
                availability.add(new LdcInsnNode(Type.getObjectType("com/google/gson/Gson")));
                availability.add(new LdcInsnNode("internal/$Gson$Types.class"));
                availability.add(new MethodInsnNode(Opcodes.INVOKEVIRTUAL, "java/lang/Class", "getResource",
                        "(Ljava/lang/String;)Ljava/net/URL;", false));
                method.instructions.insertBefore(instruction, availability);
                method.instructions.remove(instruction);
                method.instructions.set(branch, new JumpInsnNode(Opcodes.IFNULL, ((JumpInsnNode) branch).label));
                handle.markDirty();
                handle.computeMaxs();
                LOG.info("Selecting LibrarianLib Gson internals by runtime availability instead of Java version");
                return;
            }
        }
    }
}
