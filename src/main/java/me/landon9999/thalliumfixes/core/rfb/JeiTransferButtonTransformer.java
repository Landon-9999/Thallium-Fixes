package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.Fix;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.jar.Manifest;

import static org.objectweb.asm.Opcodes.*;

public final class JeiTransferButtonTransformer implements RfbClassTransformer {
    private static final String TARGET = "mezz.jei.gui.recipes.RecipeTransferButton";
    private static final String DESCRIPTOR = "(Lnet/minecraft/inventory/Container;Lnet/minecraft/entity/player/EntityPlayer;)V";

    @Override
    public String id() {
        return "jei-transfer-button";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                                        String name, ClassNodeHandle handle) {
        return TARGET.equals(name) && handle.isPresent() && ThalliumFixesConfig.enabled("compatibility")
                && Fix.AE2_JEI_TRANSFER_BUTTON.enabled();
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                               String name, ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null || !TARGET.replace('.', '/').equals(node.name)) return;

        boolean hasUpdate = false;
        for (MethodNode method : node.methods) {
            if (!DESCRIPTOR.equals(method.desc)) continue;
            if ("init".equals(method.name)) return;
            if ("update".equals(method.name) && (method.access & (ACC_PUBLIC | ACC_STATIC | ACC_ABSTRACT)) == ACC_PUBLIC) {
                hasUpdate = true;
            }
        }
        if (!hasUpdate) return;

        MethodNode init = new MethodNode(ACC_PUBLIC, "init", DESCRIPTOR, null, null);
        init.visitVarInsn(ALOAD, 0);
        init.visitVarInsn(ALOAD, 1);
        init.visitVarInsn(ALOAD, 2);
        init.visitMethodInsn(INVOKEVIRTUAL, node.name, "update", DESCRIPTOR, false);
        init.visitInsn(RETURN);
        init.visitMaxs(3, 3);
        node.methods.add(init);
        handle.markDirty();
    }
}
