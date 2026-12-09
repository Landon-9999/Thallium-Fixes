package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.Fix;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.objectweb.asm.tree.*;

import java.util.Arrays;
import java.util.jar.Manifest;

import static org.objectweb.asm.Opcodes.*;

public final class Ae2JeiIngredientTooltipTransformer implements RfbClassTransformer {
    private static final String TARGET = "appeng/integration/modules/jei/JEIMissingItem";
    private static final String CALLBACK = "appeng/integration/modules/jei/CraftableCallBack";
    private static final String LAYOUT = "mezz/jei/api/gui/IRecipeLayout";
    private static final String GROUP = "mezz/jei/api/gui/IGuiItemStackGroup";
    private static final String CONTAINER = "Lnet/minecraft/inventory/Container;";
    private static final String ITEMS = "Lappeng/api/storage/data/IItemList;";

    @Override
    public String id() {
        return "ae2-jei-ingredient-tooltip";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                                        String name, ClassNodeHandle handle) {
        return "appeng.integration.modules.jei.JEIMissingItem".equals(name) && handle.isPresent()
                && ThalliumFixesConfig.enabled("compatibility") && Fix.AE2_JEI_INGREDIENT_TOOLTIP.enabled();
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                               String name, ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null || !TARGET.equals(node.name)) return;
        for (MethodNode method : node.methods) {
            if ("<init>".equals(method.name) && ("(" + CONTAINER + "L" + LAYOUT + ";)V").equals(method.desc)
                    && guardRegistration(method)) {
                handle.computeFrames();
                handle.markDirty();
                return;
            }
        }
    }

    private static boolean guardRegistration(MethodNode method) {
        AbstractInsnNode[] code = Arrays.stream(method.instructions.toArray()).filter(n -> n.getOpcode() >= 0)
                .toArray(AbstractInsnNode[]::new);
        int liveItems = -1;
        for (int i = 0; i + 7 < code.length; i++) {
            if (code[i].getOpcode() == GETFIELD && code[i + 1].getOpcode() == ASTORE) {
                FieldInsnNode field = (FieldInsnNode) code[i];
                if ("appeng/container/implementations/ContainerMEMonitorable".equals(field.owner)
                        && "items".equals(field.name) && ITEMS.equals(field.desc)) {
                    liveItems = ((VarInsnNode) code[i + 1]).var;
                }
            }
            if (liveItems < 0 || !loads(code[i], 2)
                    || !calls(code[i + 1], LAYOUT, "getItemStacks", "()L" + GROUP + ";")
                    || code[i + 2].getOpcode() != NEW || !CALLBACK.equals(((TypeInsnNode) code[i + 2]).desc)
                    || code[i + 3].getOpcode() != DUP || !loads(code[i + 4], 1) || code[i + 5].getOpcode() != ALOAD
                    || !calls(code[i + 6], CALLBACK, "<init>", "(" + CONTAINER + ITEMS + ")V")
                    || !calls(code[i + 7], GROUP, "addTooltipCallback", "(Lmezz/jei/api/gui/ITooltipCallback;)V")) continue;
            if (loads(code[i + 5], liveItems)) return false;

            LabelNode done = new LabelNode();
            InsnList guard = new InsnList();
            guard.add(new VarInsnNode(ALOAD, 2));
            guard.add(new MethodInsnNode(INVOKESTATIC,
                    "me/landon9999/thalliumfixes/client/jei/transfer/Ae2TooltipLayouts", "register", "(Ljava/lang/Object;)Z", false));
            guard.add(new JumpInsnNode(IFEQ, done));
            method.instructions.insertBefore(code[i], guard);
            ((VarInsnNode) code[i + 5]).var = liveItems;
            method.instructions.insert(code[i + 7], done);
            return true;
        }
        return false;
    }

    private static boolean loads(AbstractInsnNode node, int var) {
        return node.getOpcode() == ALOAD && ((VarInsnNode) node).var == var;
    }

    private static boolean calls(AbstractInsnNode node, String owner, String name, String desc) {
        if (!(node instanceof MethodInsnNode)) return false;
        MethodInsnNode call = (MethodInsnNode) node;
        return owner.equals(call.owner) && name.equals(call.name) && desc.equals(call.desc);
    }
}
