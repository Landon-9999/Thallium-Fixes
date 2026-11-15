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
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.jar.Manifest;

public final class ForgeListenerListTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/Forge Listener Cache");
    private static final String TARGET = "net.minecraftforge.fml.common.eventhandler.ListenerList$ListenerListInst";
    private static final String LISTENERS = "[Lnet/minecraftforge/fml/common/eventhandler/IEventListener;";

    @Override
    public String id() {
        return "forge-listener-cache";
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
            LOG.warn("Cannot release Forge listener cache: missing class data");
            return;
        }
        MethodNode invalidate = null;
        MethodNode get = null;
        boolean hasBuilder = false;
        boolean hasCache = false;
        for (FieldNode field : node.fields) {
            if ("listeners".equals(field.name) && LISTENERS.equals(field.desc)) hasCache = true;
        }
        for (MethodNode method : node.methods) {
            if ((method.access & Opcodes.ACC_STATIC) != 0) continue;
            if ("forceRebuild".equals(method.name) && "()V".equals(method.desc)) invalidate = method;
            if ("getListeners".equals(method.name) && ("()" + LISTENERS).equals(method.desc)) get = method;
            if ("buildCache".equals(method.name) && "()V".equals(method.desc)) hasBuilder = true;
        }
        if (!hasCache || !hasBuilder || invalidate == null || get == null) {
            LOG.warn("Cannot release Forge listener cache: unsupported listener-list layout");
            return;
        }
        for (AbstractInsnNode instruction = invalidate.instructions.getFirst(); instruction != null;
             instruction = instruction.getNext()) {
            if (instruction instanceof FieldInsnNode) {
                FieldInsnNode field = (FieldInsnNode) instruction;
                if (field.getOpcode() == Opcodes.PUTFIELD && node.name.equals(field.owner)
                        && "listeners".equals(field.name) && LISTENERS.equals(field.desc)) return;
            }
        }
        InsnList release = new InsnList();
        release.add(new VarInsnNode(Opcodes.ALOAD, 0));
        release.add(new InsnNode(Opcodes.ACONST_NULL));
        release.add(new FieldInsnNode(Opcodes.PUTFIELD, node.name, "listeners", LISTENERS));
        invalidate.instructions.insert(release);

        for (AbstractInsnNode instruction = get.instructions.getFirst(); instruction != null;
             instruction = instruction.getNext()) {
            if (instruction.getOpcode() != Opcodes.ARETURN) continue;
            LabelNode retry = new LabelNode();
            LabelNode ready = new LabelNode();
            InsnList snapshot = new InsnList();
            snapshot.add(retry);
            snapshot.add(new InsnNode(Opcodes.DUP));
            snapshot.add(new JumpInsnNode(Opcodes.IFNONNULL, ready));
            snapshot.add(new InsnNode(Opcodes.POP));
            snapshot.add(new VarInsnNode(Opcodes.ALOAD, 0));
            snapshot.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, node.name, "buildCache", "()V", false));
            snapshot.add(new VarInsnNode(Opcodes.ALOAD, 0));
            snapshot.add(new FieldInsnNode(Opcodes.GETFIELD, node.name, "listeners", LISTENERS));
            snapshot.add(new JumpInsnNode(Opcodes.GOTO, retry));
            snapshot.add(ready);
            get.instructions.insertBefore(instruction, snapshot);
        }
        handle.markDirty();
        handle.computeFrames();
    }
}
