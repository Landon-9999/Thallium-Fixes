package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.util.ArrayList;
import java.util.List;
import java.util.jar.Manifest;

final class BundleMouseTweaksTransformer implements RfbClassTransformer {
    private static final String CONTAINER = "net.minecraftforge.fml.common.FMLModContainer";
    private static final String LATE_MIXINS = "surreal.bundles.core.BundlesLateMixins";
    private static final String MOUSE_TWEAKS = "yalter.mousetweaks.Main";
    private static final String HOOKS = "me/landon9999/thalliumfixes/core/rfb/BundleMouseTweaksHooks";
    private static final String DRAG_HOOK = "(Ljava/lang/Object;Ljava/lang/Object;)Z";

    @Override
    public String id() {
        return "bundle-mouse-tweaks";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
                                        ClassNodeHandle handle) {
        return handle.isPresent() && (CONTAINER.equals(name) || LATE_MIXINS.equals(name) || MOUSE_TWEAKS.equals(name))
                && ThalliumFixesConfig.enabled("compatibility")
                && (!MOUSE_TWEAKS.equals(name)
                || loader.asURLClassLoader().getResource("surreal/bundles/items/ItemBundle.class") != null);
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest, String name,
                               ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        boolean changed = switch (name) {
            case CONTAINER -> patchDescriptor(node);
            case LATE_MIXINS -> patchMixinQueue(node);
            case MOUSE_TWEAKS -> patchLegacyDragging(node);
            default -> false;
        };
        if (changed) handle.markDirty();
    }

    private static boolean patchDescriptor(ClassNode node) {
        for (MethodNode method : node.methods) {
            if (!"<init>".equals(method.name) || !method.desc.equals(
                    "(Ljava/lang/String;Lnet/minecraftforge/fml/common/discovery/ModCandidate;Ljava/util/Map;)V")) continue;
            InsnList patch = new InsnList();
            patch.add(new VarInsnNode(Opcodes.ALOAD, 1));
            patch.add(new VarInsnNode(Opcodes.ALOAD, 3));
            patch.add(hook("descriptor", "(Ljava/lang/String;Ljava/util/Map;)Ljava/util/Map;"));
            patch.add(new VarInsnNode(Opcodes.ASTORE, 3));
            method.instructions.insert(patch);
            method.maxStack = Math.max(method.maxStack, 2);
            return true;
        }
        return false;
    }

    private static boolean patchMixinQueue(ClassNode node) {
        for (MethodNode method : node.methods) {
            if (!"shouldMixinConfigQueue".equals(method.name) || !"(Ljava/lang/String;)Z".equals(method.desc)) continue;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
                 instruction = instruction.getNext()) {
                if (instruction instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESTATIC
                        && call.owner.equals("net/minecraftforge/fml/common/Loader")
                        && call.name.equals("isModLoaded") && call.desc.equals("(Ljava/lang/String;)Z")) {
                    method.instructions.set(call, hook("useUpstreamMixin", call.desc));
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean patchLegacyDragging(ClassNode node) {
        if (node.fields.stream().noneMatch(field -> field.name.equals("mouseState")
                && field.desc.equals("Lyalter/mousetweaks/IMouseState;"))) return false;
        for (MethodNode method : node.methods) {
            if (!"onUpdateInGui".equals(method.name)) continue;
            FieldInsnNode firstSlot = null;
            int selectedSlot = -1;
            List<JumpInsnNode> rightDragChecks = new ArrayList<>(2);
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
                 instruction = instruction.getNext()) {
                if (!(instruction instanceof FieldInsnNode field)) continue;
                if (field.getOpcode() == Opcodes.PUTSTATIC && field.owner.equals(node.name)
                        && field.name.equals("firstRightClickedSlot") && field.getPrevious() instanceof VarInsnNode load
                        && load.getOpcode() == Opcodes.ALOAD) {
                    firstSlot = field;
                    selectedSlot = load.var;
                } else if (firstSlot != null && field.getOpcode() == Opcodes.GETFIELD
                        && field.owner.equals("yalter/mousetweaks/Config") && field.name.equals("rmbTweak")
                        && field.getNext() instanceof JumpInsnNode branch && branch.getOpcode() == Opcodes.IFEQ) {
                    rightDragChecks.add(branch);
                }
            }
            if (rightDragChecks.size() != 2) return false;
            for (JumpInsnNode branch : rightDragChecks) {
                InsnList patch = new InsnList();
                patch.add(new FieldInsnNode(Opcodes.GETSTATIC, firstSlot.owner, firstSlot.name, firstSlot.desc));
                patch.add(new VarInsnNode(Opcodes.ALOAD, selectedSlot));
                patch.add(hook("canDrag", DRAG_HOOK));
                patch.add(new JumpInsnNode(Opcodes.IFEQ, branch.label));
                method.instructions.insert(branch, patch);
            }
            method.maxStack = Math.max(method.maxStack, 2);
            return true;
        }
        return false;
    }

    private static MethodInsnNode hook(String name, String descriptor) {
        return new MethodInsnNode(Opcodes.INVOKESTATIC, HOOKS, name, descriptor, false);
    }
}
