package me.landon9999.thalliumfixes.client.jei;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Method;

public final class CompactNbt {
    private static final MethodHandle WRITE_LEAF = leafWriter();

    private CompactNbt() {
    }

    private static MethodHandle leafWriter() {
        try {
            Method write;
            try {
                write = NBTBase.class.getDeclaredMethod("write", DataOutput.class);
            } catch (NoSuchMethodException e) {
                write = NBTBase.class.getDeclaredMethod("func_74734_a", DataOutput.class);
            }
            write.setAccessible(true);
            return MethodHandles.lookup().unreflect(write);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static byte[] encode(NBTTagCompound tag) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            DataOutputStream out = new DataOutputStream(bytes);
            out.writeByte(tag.getId());
            out.writeUTF("");
            writePayload(tag, out);
        } catch (RuntimeException | Error e) {
            throw e;
        } catch (Throwable e) {
            throw new IllegalStateException("Could not encode JEI recipe data", e);
        }
        return bytes.toByteArray();
    }

    private static void writePayload(NBTBase tag, DataOutput out) throws Throwable {
        if (tag instanceof NBTTagCompound compound) {
            for (String name : compound.getKeySet()) {
                NBTBase child = compound.getTag(name);
                out.writeByte(child.getId());
                out.writeUTF(name);
                writePayload(child, out);
            }
            out.writeByte(0);
        } else if (tag instanceof NBTTagList list) {
            out.writeByte(list.getTagType());
            int size = list.tagCount();
            out.writeInt(size);
            for (int i = 0; i < size; i++) writePayload(list.get(i), out);
        } else {
            WRITE_LEAF.invokeExact(tag, out);
        }
    }

    public static NBTTagCompound decode(byte[] bytes) {
        try {
            return CompressedStreamTools.read(new DataInputStream(new ByteArrayInputStream(bytes)));
        } catch (IOException e) {
            throw new IllegalStateException("Could not decode JEI recipe data", e);
        }
    }
}
