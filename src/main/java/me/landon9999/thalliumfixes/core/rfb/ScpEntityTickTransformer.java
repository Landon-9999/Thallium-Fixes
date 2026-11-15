package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.Fix;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.jar.Manifest;

import static org.objectweb.asm.Opcodes.*;

public final class ScpEntityTickTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/SCP");
    private static final String TARGET = "alexiy.secure.contain.protect.events.CommonEvents";
    private static final String CAPABILITIES = "alexiy/secure/contain/protect/capability/Capabilities";
    private static final String CAPABILITY = "Lnet/minecraftforge/common/capabilities/Capability;";
    private static final String PARAMETERS = "(" + CAPABILITY + "Lnet/minecraft/util/EnumFacing;)";
    private static final String[] FIELDS = {
            "CRYSTALLIZABLE_CAPABILITY", "GUILT_MOB_CAPABILITY", "INFECTIONABLE",
            "SHADOW_INFESTATION_CAPABILITY", "VERMIN_GOD_CAPABILITY"
    };

    @Override
    public String id() {
        return "scp-entity-tick";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                                        String name, ClassNodeHandle handle) {
        return TARGET.equals(name) && handle.isPresent() && ThalliumFixesConfig.enabled("server")
                && Fix.SCP_ENTITY_TICK_FAST_PATH.enabled();
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                               String name, ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null || !TARGET.equals(name) || !TARGET.replace('.', '/').equals(node.name)) return;
        MethodNode tick = null;
        for (MethodNode method : node.methods) {
            if ("onEntityUpdate".equals(method.name)
                    && "(Lnet/minecraftforge/event/entity/living/LivingEvent$LivingUpdateEvent;)V".equals(method.desc)) {
                tick = method;
            }
        }
        AbstractInsnNode[][] lookups = new AbstractInsnNode[FIELDS.length][];
        if (tick != null) {
            for (int i = 0; i < FIELDS.length; i++) lookups[i] = findLookup(tick, FIELDS[i]);
        }
        for (AbstractInsnNode[] lookup : lookups) {
            if (lookup == null) {
                LOG.warn("Skipping SCP entity tick optimization: unsupported capability dispatch");
                return;
            }
        }
        AbstractInsnNode[] vermin = findVerminUpdate(lookups[4]);
        if (vermin == null) {
            LOG.warn("Skipping SCP entity tick optimization: unsupported effect dispatch");
            return;
        }
        int local = tick.maxLocals++;
        for (AbstractInsnNode[] lookup : lookups) replaceLookup(tick, lookup, local);
        tick.instructions.set(vermin[0], new VarInsnNode(ALOAD, local));
        for (int i = 1; i < vermin.length; i++) tick.instructions.remove(vermin[i]);
        handle.markDirty();
        handle.computeFrames();
    }

    private static AbstractInsnNode[] findLookup(MethodNode method, String field) {
        AbstractInsnNode[] found = null;
        for (AbstractInsnNode instruction : method.instructions.toArray()) {
            if (!(instruction instanceof FieldInsnNode)) continue;
            FieldInsnNode capability = (FieldInsnNode) instruction;
            if (capability.getOpcode() != GETSTATIC || !CAPABILITIES.equals(capability.owner)
                    || !field.equals(capability.name) || !CAPABILITY.equals(capability.desc)) continue;
            AbstractInsnNode[] code = sequence(previous(instruction), 10);
            if (!matchesLookup(code)) continue;
            if (found != null) return null;
            found = code;
        }
        return found;
    }

    private static boolean matchesLookup(AbstractInsnNode[] code) {
        if (code[9] == null || code[0].getOpcode() != ALOAD || code[2].getOpcode() != ACONST_NULL
                || code[4].getOpcode() != IFEQ || code[5].getOpcode() != ALOAD
                || code[6].getOpcode() != GETSTATIC || code[7].getOpcode() != ACONST_NULL
                || code[9].getOpcode() != CHECKCAST) return false;
        FieldInsnNode first = (FieldInsnNode) code[1];
        FieldInsnNode second = (FieldInsnNode) code[6];
        if (((VarInsnNode) code[0]).var != ((VarInsnNode) code[5]).var
                || !first.owner.equals(second.owner) || !first.name.equals(second.name)
                || !first.desc.equals(second.desc)) return false;
        return isEntityCall(code[3], "hasCapability", PARAMETERS + "Z")
                && isEntityCall(code[8], "getCapability", PARAMETERS + "Ljava/lang/Object;")
                && ((MethodInsnNode) code[3]).owner.equals(((MethodInsnNode) code[8]).owner);
    }

    private static AbstractInsnNode[] findVerminUpdate(AbstractInsnNode[] lookup) {
        AbstractInsnNode[] code = sequence(next(lookup[9]), 8);
        if (code[7] == null || !(code[0] instanceof MethodInsnNode) || code[1].getOpcode() != IFEQ
                || code[2].getOpcode() != ALOAD || code[3].getOpcode() != GETSTATIC
                || code[4].getOpcode() != ACONST_NULL || code[6].getOpcode() != CHECKCAST
                || code[7].getOpcode() != ALOAD) return null;
        MethodInsnNode check = (MethodInsnNode) code[0];
        FieldInsnNode field = (FieldInsnNode) code[3];
        String type = ((TypeInsnNode) lookup[9]).desc;
        AbstractInsnNode update = next(code[7]);
        if (check.getOpcode() != INVOKEINTERFACE || !type.equals(check.owner)
                || !"isVerminGod".equals(check.name) || !"()Z".equals(check.desc)
                || !CAPABILITIES.equals(field.owner) || !FIELDS[4].equals(field.name)
                || !CAPABILITY.equals(field.desc) || ((VarInsnNode) lookup[0]).var != ((VarInsnNode) code[2]).var
                || ((VarInsnNode) lookup[0]).var != ((VarInsnNode) code[7]).var
                || !isEntityCall(code[5], "getCapability", PARAMETERS + "Ljava/lang/Object;")
                || !type.equals(((TypeInsnNode) code[6]).desc)
                || !(update instanceof MethodInsnNode)) return null;
        MethodInsnNode call = (MethodInsnNode) update;
        if (call.getOpcode() != INVOKEINTERFACE || !type.equals(call.owner)
                || !"updateVerminStatus".equals(call.name)
                || !"(Lnet/minecraft/entity/EntityLivingBase;)V".equals(call.desc)
                || ((JumpInsnNode) code[1]).label != ((JumpInsnNode) lookup[4]).label) return null;
        return new AbstractInsnNode[]{code[2], code[3], code[4], code[5], code[6]};
    }

    private static void replaceLookup(MethodNode method, AbstractInsnNode[] code, int local) {
        MethodInsnNode get = (MethodInsnNode) code[8];
        method.instructions.set(code[3], new MethodInsnNode(INVOKEVIRTUAL, get.owner, get.name, get.desc, false));
        InsnList store = new InsnList();
        store.add(new InsnNode(DUP));
        store.add(new VarInsnNode(ASTORE, local));
        method.instructions.insertBefore(code[4], store);
        method.instructions.set(code[4], new JumpInsnNode(IFNULL, ((JumpInsnNode) code[4]).label));
        method.instructions.set(code[5], new VarInsnNode(ALOAD, local));
        method.instructions.remove(code[6]);
        method.instructions.remove(code[7]);
        method.instructions.remove(code[8]);
    }

    private static boolean isEntityCall(AbstractInsnNode instruction, String name, String descriptor) {
        if (!(instruction instanceof MethodInsnNode)) return false;
        MethodInsnNode call = (MethodInsnNode) instruction;
        return call.getOpcode() == INVOKEVIRTUAL && name.equals(call.name) && descriptor.equals(call.desc)
                && ("net/minecraft/entity/EntityLiving".equals(call.owner)
                || "net/minecraft/entity/EntityLivingBase".equals(call.owner));
    }

    private static AbstractInsnNode[] sequence(AbstractInsnNode first, int length) {
        AbstractInsnNode[] code = new AbstractInsnNode[length];
        for (int i = 0; i < length && first != null; i++, first = next(first)) code[i] = first;
        return code;
    }

    private static AbstractInsnNode next(AbstractInsnNode instruction) {
        do {
            instruction = instruction.getNext();
        } while (instruction != null && instruction.getOpcode() < 0);
        return instruction;
    }

    private static AbstractInsnNode previous(AbstractInsnNode instruction) {
        do {
            instruction = instruction.getPrevious();
        } while (instruction != null && instruction.getOpcode() < 0);
        return instruction;
    }
}
