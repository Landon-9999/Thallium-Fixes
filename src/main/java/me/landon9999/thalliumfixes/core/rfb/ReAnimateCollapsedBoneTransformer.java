package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.Fix;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Label;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.util.jar.Manifest;

import static org.objectweb.asm.Opcodes.*;

public final class ReAnimateCollapsedBoneTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/ReAnimate");
    private static final String TARGET = "com.dungeon_additions.da.entity.render.gaelon_dungeon.RenderReAnimate";
    private static final String PARENT = "com/dungeon_additions/da/entity/render/util/RenderGeoExtended";
    private static final String ENTITY = "Lcom/dungeon_additions/da/entity/gaelon_dungeon/EntityReAnimate;";
    private static final String BONE = "software/bernie/geckolib3/geo/render/built/GeoBone";
    private static final String RENDER = "(Lnet/minecraft/client/renderer/BufferBuilder;L" + BONE + ";FFFF)V";

    @Override
    public String id() {
        return "reanimate-collapsed-bones";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                                        String name, ClassNodeHandle handle) {
        return TARGET.equals(name) && handle.isPresent() && ThalliumFixesConfig.enabled("compatibility")
                && Fix.SKIP_COLLAPSED_REANIMATE_BONES.enabled();
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                               String name, ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null || !TARGET.equals(name) || !TARGET.replace('.', '/').equals(node.name)) return;
        for (MethodNode method : node.methods) {
            if ("renderRecursively".equals(method.name) && RENDER.equals(method.desc)) return;
        }
        if (!PARENT.equals(node.superName)
                || !returnsNull(node, "getHeldItemForBone", "(Ljava/lang/String;" + ENTITY + ")Lnet/minecraft/item/ItemStack;")
                || !returnsNull(node, "getHeldBlockForBone", "(Ljava/lang/String;" + ENTITY + ")Lnet/minecraft/block/state/IBlockState;")
                || !returnsNull(node, "getTextureForBone", "(Ljava/lang/String;" + ENTITY + ")Lnet/minecraft/util/ResourceLocation;")) {
            LOG.warn("Skipping ReAnimate collapsed bones: unsupported renderer hooks");
            return;
        }
        MethodNode render = new MethodNode(ACC_PUBLIC, "renderRecursively", RENDER, null, null);
        render.visitCode();
        Label visible = new Label();
        for (String getter : new String[]{"getScaleX", "getScaleY", "getScaleZ"}) {
            render.visitVarInsn(ALOAD, 2);
            render.visitMethodInsn(INVOKEVIRTUAL, BONE, getter, "()F", false);
            render.visitInsn(FCONST_0);
            render.visitInsn(FCMPL);
            render.visitJumpInsn(IFNE, visible);
        }
        render.visitInsn(RETURN);
        render.visitLabel(visible);
        render.visitFrame(F_SAME, 0, null, 0, null);
        render.visitVarInsn(ALOAD, 0);
        render.visitVarInsn(ALOAD, 1);
        render.visitVarInsn(ALOAD, 2);
        for (int i = 3; i <= 6; i++) render.visitVarInsn(FLOAD, i);
        render.visitMethodInsn(INVOKESPECIAL, PARENT, "renderRecursively", RENDER, false);
        render.visitInsn(RETURN);
        render.visitMaxs(7, 7);
        render.visitEnd();
        node.methods.add(render);
        handle.markDirty();
        handle.computeMaxs();
        LOG.info("Skipping fully zero-scaled ReAnimate bone subtrees before geometry and glow rendering");
    }

    private static boolean returnsNull(ClassNode node, String name, String descriptor) {
        for (MethodNode method : node.methods) {
            if (!name.equals(method.name) || !descriptor.equals(method.desc) || (method.access & ACC_STATIC) != 0) continue;
            int count = 0;
            for (AbstractInsnNode instruction : method.instructions.toArray()) {
                if (instruction.getOpcode() < 0) continue;
                if (instruction.getOpcode() != (count == 0 ? ACONST_NULL : ARETURN) || ++count > 2) return false;
            }
            return count == 2;
        }
        return false;
    }
}
