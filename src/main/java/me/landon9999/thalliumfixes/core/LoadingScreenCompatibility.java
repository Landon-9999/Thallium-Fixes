package me.landon9999.thalliumfixes.core;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.io.InputStream;

final class LoadingScreenCompatibility {
    private static final String ROOT = "alexiil/mc/mod/load/";

    private LoadingScreenCompatibility() { }

    static boolean supports(ClassLoader loader) {
        try {
            ClassNode renderer = read(loader, "baked/render/BakedTextRender");
            if (renderer == null || !hasDouble(renderer, "_width") || !hasDouble(renderer, "_scale")
                    || !drawsText(renderer)) return false;
            ClassNode json = read(loader, "json/subtypes/JsonRenderText");
            if (json == null) return false;
            for (MethodNode method : json.methods) {
                if (method.name.equals("actuallyBake") && method.desc.equals("(L" + ROOT
                        + "repackage/buildcraft/lib/expression/FunctionContext;)L" + ROOT + "baked/render/BakedTextRenderStatic;")) return true;
            }
            return false;
        } catch (IOException | IllegalArgumentException unreadable) {
            return false;
        }
    }

    private static ClassNode read(ClassLoader loader, String name) throws IOException {
        try (InputStream in = loader.getResourceAsStream(ROOT + name + ".class")) {
            if (in == null) return null;
            ClassNode node = new ClassNode();
            new ClassReader(in).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
            return node;
        }
    }

    private static boolean hasDouble(ClassNode node, String name) {
        for (FieldNode field : node.fields) {
            if (field.name.equals(name) && field.desc.equals("D")) return true;
        }
        return false;
    }

    private static boolean drawsText(ClassNode renderer) {
        for (MethodNode method : renderer.methods) {
            if (!method.name.equals("render")) continue;
            for (AbstractInsnNode insn = method.instructions.getFirst(); insn != null; insn = insn.getNext()) {
                if (!(insn instanceof MethodInsnNode)) continue;
                MethodInsnNode call = (MethodInsnNode) insn;
                if (call.owner.equals("net/minecraft/client/gui/FontRenderer")
                        && (call.name.equals("drawString") || call.name.equals("func_175065_a"))
                        && call.desc.equals("(Ljava/lang/String;FFIZ)I")) return true;
            }
        }
        return false;
    }
}
