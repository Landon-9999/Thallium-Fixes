package me.landon9999.thalliumfixes.client.jei;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public final class CompactNbt {
    private CompactNbt() {
    }

    public static byte[] encode(NBTTagCompound tag) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try {
            CompressedStreamTools.write(tag, new DataOutputStream(bytes));
        } catch (IOException e) {
            throw new IllegalStateException("Could not encode JEI recipe data", e);
        }
        return bytes.toByteArray();
    }

    public static NBTTagCompound decode(byte[] bytes) {
        try {
            return CompressedStreamTools.read(new DataInputStream(new ByteArrayInputStream(bytes)));
        } catch (IOException e) {
            throw new IllegalStateException("Could not decode JEI recipe data", e);
        }
    }
}
