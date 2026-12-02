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
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.jar.Manifest;

public final class ImpossibleLibraryClassDefinitionTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/The Impossible Library");
    private static final String ROOT = "mods/thecomputerizer/theimpossiblelibrary/";
    private static final String TARGET = ROOT + "legacy/v12/m2/core/asm/ModContainerWriter1_12_2";
    private static final String TARGET_NAME = TARGET.replace('/', '.');
    private static final String CANDIDATE = ROOT + "legacy/v12/m2/core/InjectedModCandidate1_12_2";
    private static final String CANDIDATE_NAME = CANDIDATE.replace('/', '.');

    @Override
    public String id() {
        return "impossible-library-class-definition";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
                                        ClassNodeHandle handle) {
        return (TARGET_NAME.equals(name) || CANDIDATE_NAME.equals(name)) && handle.isPresent()
                && ThalliumFixesConfig.enabled("compatibility");
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
                               ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null) return;
        boolean writer = TARGET.equals(node.name);
        if (!writer && !CANDIDATE.equals(node.name)) return;
        String methodName = writer ? "writeModContainer" : "getCandidateMap";
        String descriptor = writer
                ? "(Lnet/minecraft/launchwrapper/LaunchClassLoader;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;"
                : "()Ljava/util/Map;";
        for (MethodNode method : node.methods) {
            if (!methodName.equals(method.name) || !descriptor.equals(method.desc)) continue;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
                 instruction = instruction.getNext()) {
                if (!isCall(instruction, ROOT + "api/core/ClassHelper", "defineClass",
                        "(Ljava/lang/ClassLoader;Ljava/lang/String;[B)Ljava/lang/Class;")) continue;
                AbstractInsnNode bytes = previous(instruction);
                AbstractInsnNode className = previous(bytes);
                AbstractInsnNode classLoader = previous(className);
                AbstractInsnNode branch = previous(classLoader);
                AbstractInsnNode javaCheck = previous(branch);
                if (bytes == null || bytes.getOpcode() != Opcodes.ALOAD
                        || className == null || className.getOpcode() != Opcodes.ALOAD
                        || classLoader == null
                        || (writer ? classLoader.getOpcode() != Opcodes.ALOAD : !isLaunchClassLoader(classLoader))
                        || !(branch instanceof JumpInsnNode) || branch.getOpcode() != Opcodes.IFEQ
                        || (writer ? !isCall(javaCheck, ROOT + "api/core/JVMHelper", "isJava8", "()Z")
                                : javaCheck == null || javaCheck.getOpcode() != Opcodes.ILOAD)) continue;
                method.instructions.remove(javaCheck);
                method.instructions.remove(branch);
                handle.markDirty();
                handle.computeFrames();
                LOG.info("Using portable class definition in {}", node.name);
                return;
            }
        }
    }

    private static boolean isLaunchClassLoader(AbstractInsnNode instruction) {
        if (!(instruction instanceof FieldInsnNode) || instruction.getOpcode() != Opcodes.GETSTATIC) return false;
        FieldInsnNode field = (FieldInsnNode) instruction;
        return "net/minecraft/launchwrapper/Launch".equals(field.owner) && "classLoader".equals(field.name)
                && "Lnet/minecraft/launchwrapper/LaunchClassLoader;".equals(field.desc);
    }

    private static boolean isCall(AbstractInsnNode instruction, String owner, String name, String descriptor) {
        if (!(instruction instanceof MethodInsnNode) || instruction.getOpcode() != Opcodes.INVOKESTATIC) return false;
        MethodInsnNode call = (MethodInsnNode) instruction;
        return owner.equals(call.owner) && name.equals(call.name) && descriptor.equals(call.desc) && !call.itf;
    }

    private static AbstractInsnNode previous(AbstractInsnNode instruction) {
        if (instruction == null) return null;
        do {
            instruction = instruction.getPrevious();
        } while (instruction != null && instruction.getOpcode() < 0);
        return instruction;
    }
}
