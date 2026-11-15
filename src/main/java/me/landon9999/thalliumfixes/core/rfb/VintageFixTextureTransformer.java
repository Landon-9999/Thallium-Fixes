package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.jar.Manifest;

public final class VintageFixTextureTransformer implements RfbClassTransformer {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/VintageFix Texture Pixels");
    private static final String TARGET = "net.minecraft.client.renderer.texture.SimpleTexture";
    private static final String SOURCE = "org.embeddedt.vintagefix.mixin.textures.MixinSimpleTexture";
    private static final String MERGED = "Lorg/spongepowered/asm/mixin/transformer/meta/MixinMerged;";

    @Override
    public String id() {
        return "vintagefix-texture-pixels";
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
        if (node == null) return;
        boolean changed = false;
        for (MethodNode method : node.methods) {
            if ((method.access & Opcodes.ACC_STATIC) != 0 || !isVintageFixMethod(method)) continue;
            boolean readsPixels = false;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
                 instruction = instruction.getNext()) {
                if (instruction instanceof FieldInsnNode) {
                    FieldInsnNode field = (FieldInsnNode) instruction;
                    if (field.getOpcode() == Opcodes.GETFIELD && node.name.equals(field.owner)
                            && "imageData".equals(field.name) && "[[I".equals(field.desc)) readsPixels = true;
                }
            }
            if (!readsPixels) continue;
            int uploads = 0;
            for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
                 instruction = instruction.getNext()) {
                if (!(instruction instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (call.getOpcode() != Opcodes.INVOKESTATIC
                        || !"net/minecraft/client/renderer/texture/TextureUtil".equals(call.owner)
                        || !("uploadTextureMipmap".equals(call.name) || "func_147955_a".equals(call.name))
                        || !"([[IIIIIZZ)V".equals(call.desc)) continue;
                uploads++;
                if (isReleasedAfter(call, node.name)) continue;
                InsnList release = new InsnList();
                release.add(new VarInsnNode(Opcodes.ALOAD, 0));
                release.add(new InsnNode(Opcodes.ACONST_NULL));
                release.add(new FieldInsnNode(Opcodes.PUTFIELD, node.name, "imageData", "[[I"));
                method.instructions.insert(call, release);
                changed = true;
            }
            if (uploads == 0) LOG.warn("Cannot release VintageFix texture pixels: unsupported upload in {}", method.name);
        }
        if (changed) handle.markDirty();
    }

    private static boolean isVintageFixMethod(MethodNode method) {
        if (method.visibleAnnotations == null) return false;
        for (AnnotationNode annotation : method.visibleAnnotations) {
            if (!MERGED.equals(annotation.desc) || annotation.values == null) continue;
            for (int i = 0; i + 1 < annotation.values.size(); i += 2) {
                if ("mixin".equals(annotation.values.get(i)) && SOURCE.equals(annotation.values.get(i + 1))) return true;
            }
        }
        return false;
    }

    private static boolean isReleasedAfter(AbstractInsnNode instruction, String owner) {
        AbstractInsnNode receiver = nextInstruction(instruction);
        if (!(receiver instanceof VarInsnNode) || receiver.getOpcode() != Opcodes.ALOAD
                || ((VarInsnNode) receiver).var != 0) return false;
        AbstractInsnNode value = nextInstruction(receiver);
        if (value == null || value.getOpcode() != Opcodes.ACONST_NULL) return false;
        AbstractInsnNode store = nextInstruction(value);
        if (!(store instanceof FieldInsnNode)) return false;
        FieldInsnNode field = (FieldInsnNode) store;
        return field.getOpcode() == Opcodes.PUTFIELD && owner.equals(field.owner)
                && "imageData".equals(field.name) && "[[I".equals(field.desc);
    }

    private static AbstractInsnNode nextInstruction(AbstractInsnNode instruction) {
        do {
            instruction = instruction.getNext();
        } while (instruction != null && instruction.getOpcode() < 0);
        return instruction;
    }
}
