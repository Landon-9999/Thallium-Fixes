package me.landon9999.thalliumfixes.core.rfb;

import com.gtnewhorizons.retrofuturabootstrap.api.ClassNodeHandle;
import com.gtnewhorizons.retrofuturabootstrap.api.ExtensibleClassLoader;
import com.gtnewhorizons.retrofuturabootstrap.api.RfbClassTransformer;
import me.landon9999.thalliumfixes.core.ThalliumFixesConfig;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

import java.util.jar.Manifest;

import static org.objectweb.asm.Opcodes.*;

public final class SmoothFontMatrixTransformer implements RfbClassTransformer {
    private static final String CACHE = "me/landon9999/thalliumfixes/client/smoothfont/SmoothFontMatrixCache";
    private static final String GL = "org/lwjgl/opengl/GL";
    private static final String CAPABILITIES = "org/lwjgl/opengl/GLCapabilities";
    private static final String JNI = "org/lwjgl/system/JNI";

    @Override
    public String id() {
        return "smoothfont-matrices";
    }

    @Override
    public boolean shouldTransformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                                        String name, ClassNodeHandle handle) {
        return isTarget(name) && handle.isPresent() && ThalliumFixesConfig.enabled("compatibility");
    }

    @Override
    public void transformClass(ExtensibleClassLoader loader, Context context, Manifest manifest,
                               String name, ClassNodeHandle handle) {
        ClassNode node = handle.getNode();
        if (node == null || !isTarget(name) || !name.replace('.', '/').equals(node.name)) return;
        boolean changed = false;
        for (MethodNode method : node.methods) {
            if ((method.access & ACC_STATIC) == 0 || (method.access & ACC_ABSTRACT) != 0) continue;
            if (startsWithInvalidation(method)) continue;
            String function = method.name.startsWith("ngl") ? method.name.substring(1) : method.name;
            if (isMatrixOwner(node.name) && isMutation(function)) {
                if ((method.access & ACC_NATIVE) != 0) {
                    replaceNative(method, function);
                    changed = true;
                } else if (dispatchesViaJni(method)) {
                    method.instructions.insert(invalidate());
                    changed = true;
                }
            } else if ((method.access & ACC_NATIVE) == 0 && isContextBoundary(node.name, method)) {
                method.instructions.insert(invalidate());
                changed = true;
            }
        }
        if (changed) handle.computeMaxs();
    }

    private static boolean isTarget(String name) {
        switch (name) {
            case "org.lwjgl.opengl.GL11":
            case "org.lwjgl.opengl.GL13":
            case "org.lwjgl.opengl.ARBTransposeMatrix":
            case "org.lwjgl.opengl.EXTDirectStateAccess":
            case "org.lwjgl.opengl.NVPathRendering":
            case "org.lwjgl.glfw.GLFW":
            case "org.lwjgl.opengl.GL":
            case "org.lwjgl.opengl.GLX":
            case "org.lwjgl.opengl.GLX13":
            case "org.lwjgl.opengl.GLXSGIMakeCurrentRead":
            case "org.lwjgl.opengl.GLXAMDGPUAssociation":
            case "org.lwjgl.opengl.WGL":
            case "org.lwjgl.opengl.WGLARBMakeCurrentRead":
            case "org.lwjgl.opengl.WGLAMDGPUAssociation":
            case "org.lwjgl.opengl.CGL":
            case "org.lwjgl.egl.EGL10":
            case "org.lwjgl.egl.EGL12":
                return true;
            default:
                return false;
        }
    }

    private static boolean isMatrixOwner(String owner) {
        switch (owner) {
            case "org/lwjgl/opengl/GL11":
            case "org/lwjgl/opengl/GL13":
            case "org/lwjgl/opengl/ARBTransposeMatrix":
            case "org/lwjgl/opengl/EXTDirectStateAccess":
            case "org/lwjgl/opengl/NVPathRendering":
                return true;
            default:
                return false;
        }
    }

    private static boolean isMutation(String name) {
        switch (name) {
            case "glLoadIdentity":
            case "glLoadMatrixf":
            case "glLoadMatrixd":
            case "glMultMatrixf":
            case "glMultMatrixd":
            case "glLoadTransposeMatrixf":
            case "glLoadTransposeMatrixd":
            case "glMultTransposeMatrixf":
            case "glMultTransposeMatrixd":
            case "glLoadTransposeMatrixfARB":
            case "glLoadTransposeMatrixdARB":
            case "glMultTransposeMatrixfARB":
            case "glMultTransposeMatrixdARB":
            case "glTranslatef":
            case "glTranslated":
            case "glRotatef":
            case "glRotated":
            case "glScalef":
            case "glScaled":
            case "glOrtho":
            case "glFrustum":
            case "glPushMatrix":
            case "glPopMatrix":
            case "glMatrixMode":
            case "glCallList":
            case "glCallLists":
            case "glNewList":
            case "glEndList":
            case "glPushAttrib":
            case "glPopAttrib":
            case "glMatrixLoadfEXT":
            case "glMatrixLoaddEXT":
            case "glMatrixMultfEXT":
            case "glMatrixMultdEXT":
            case "glMatrixLoadIdentityEXT":
            case "glMatrixRotatefEXT":
            case "glMatrixRotatedEXT":
            case "glMatrixScalefEXT":
            case "glMatrixScaledEXT":
            case "glMatrixTranslatefEXT":
            case "glMatrixTranslatedEXT":
            case "glMatrixOrthoEXT":
            case "glMatrixFrustumEXT":
            case "glMatrixPushEXT":
            case "glMatrixPopEXT":
            case "glMatrixLoadTransposefEXT":
            case "glMatrixLoadTransposedEXT":
            case "glMatrixMultTransposefEXT":
            case "glMatrixMultTransposedEXT":
            case "glMatrixLoad3x2fNV":
            case "glMatrixLoad3x3fNV":
            case "glMatrixLoadTranspose3x3fNV":
            case "glMatrixMult3x2fNV":
            case "glMatrixMult3x3fNV":
            case "glMatrixMultTranspose3x3fNV":
                return true;
            default:
                return false;
        }
    }

    private static boolean dispatchesViaJni(MethodNode method) {
        for (AbstractInsnNode instruction = method.instructions.getFirst(); instruction != null;
             instruction = instruction.getNext()) {
            if (instruction instanceof MethodInsnNode) {
                MethodInsnNode call = (MethodInsnNode) instruction;
                if (call.getOpcode() == INVOKESTATIC && JNI.equals(call.owner)
                        && call.name.startsWith("call") && Type.getReturnType(call.desc).getSort() == Type.VOID) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean startsWithInvalidation(MethodNode method) {
        AbstractInsnNode first = method.instructions.getFirst();
        while (first != null && first.getOpcode() < 0) first = first.getNext();
        if (!(first instanceof MethodInsnNode)) return false;
        MethodInsnNode call = (MethodInsnNode) first;
        return call.getOpcode() == INVOKESTATIC && CACHE.equals(call.owner)
                && "invalidate".equals(call.name) && "()V".equals(call.desc);
    }

    private static void replaceNative(MethodNode method, String function) {
        Type[] arguments = Type.getArgumentTypes(method.desc);
        if (Type.getReturnType(method.desc).getSort() != Type.VOID) {
            throw new IllegalStateException("Unsupported LWJGL matrix return type: " + method.name + method.desc);
        }
        InsnList code = new InsnList();
        code.add(invalidate());
        StringBuilder trampoline = new StringBuilder("call");
        int local = 0;
        for (Type argument : arguments) {
            int sort = argument.getSort();
            if (sort != Type.INT && sort != Type.FLOAT && sort != Type.DOUBLE && sort != Type.LONG) {
                throw new IllegalStateException("Unsupported LWJGL matrix argument: " + method.name + method.desc);
            }
            code.add(new VarInsnNode(argument.getOpcode(ILOAD), local));
            local += argument.getSize();
            if (sort == Type.LONG) trampoline.append('P');
        }
        trampoline.append('V');
        code.add(new MethodInsnNode(INVOKESTATIC, GL, "getICD", "()L" + CAPABILITIES + ";", false));
        code.add(new FieldInsnNode(GETFIELD, CAPABILITIES, function, "J"));
        String descriptor = method.desc.substring(0, method.desc.length() - 2) + "J)V";
        code.add(new MethodInsnNode(INVOKESTATIC, JNI, trampoline.toString(), descriptor, false));
        code.add(new InsnNode(RETURN));
        method.access &= ~ACC_NATIVE;
        method.instructions.add(code);
        method.maxLocals = local;
        method.maxStack = local + 2;
    }

    private static boolean isContextBoundary(String owner, MethodNode method) {
        String signature = method.name + method.desc;
        switch (owner) {
            case "org/lwjgl/glfw/GLFW":
                return "glfwMakeContextCurrent(J)V".equals(signature) || "glfwSwapBuffers(J)V".equals(signature)
                        || "glfwDestroyWindow(J)V".equals(signature) || "glfwTerminate()V".equals(signature);
            case GL:
                return "setCapabilities(Lorg/lwjgl/opengl/GLCapabilities;)V".equals(signature);
            case "org/lwjgl/opengl/GLX":
                return "glXMakeCurrent(JJJ)Z".equals(signature) || "glXDestroyContext(JJ)V".equals(signature)
                        || "glXCopyContext(JJJJ)V".equals(signature);
            case "org/lwjgl/opengl/GLX13":
                return "glXMakeContextCurrent(JJJJ)Z".equals(signature);
            case "org/lwjgl/opengl/GLXSGIMakeCurrentRead":
                return "glXMakeCurrentReadSGI(JJJJ)Z".equals(signature);
            case "org/lwjgl/opengl/GLXAMDGPUAssociation":
                return "glXMakeAssociatedContextCurrentAMD(J)Z".equals(signature)
                        || "glXDeleteAssociatedContextAMD(J)Z".equals(signature);
            case "org/lwjgl/opengl/WGL":
                return "nwglMakeCurrent(JJJ)I".equals(signature) || "nwglDeleteContext(JJ)I".equals(signature)
                        || "nwglCopyContext(JJJI)I".equals(signature);
            case "org/lwjgl/opengl/WGLARBMakeCurrentRead":
                return "wglMakeContextCurrentARB(JJJ)Z".equals(signature);
            case "org/lwjgl/opengl/WGLAMDGPUAssociation":
                return "wglMakeAssociatedContextCurrentAMD(J)Z".equals(signature)
                        || "wglDeleteAssociatedContextAMD(J)Z".equals(signature);
            case "org/lwjgl/opengl/CGL":
                return "CGLSetCurrentContext(J)I".equals(signature) || "CGLDestroyContext(J)I".equals(signature)
                        || "CGLReleaseContext(J)V".equals(signature) || "CGLCopyContext(JJI)I".equals(signature)
                        || "CGLSetVirtualScreen(JI)I".equals(signature);
            case "org/lwjgl/egl/EGL10":
                return "eglMakeCurrent(JJJJ)Z".equals(signature) || "eglDestroyContext(JJ)Z".equals(signature)
                        || "eglTerminate(J)Z".equals(signature);
            case "org/lwjgl/egl/EGL12":
                return "eglReleaseThread()Z".equals(signature) || "eglBindAPI(I)Z".equals(signature);
            default:
                return false;
        }
    }

    private static MethodInsnNode invalidate() {
        return new MethodInsnNode(INVOKESTATIC, CACHE, "invalidate", "()V", false);
    }
}
