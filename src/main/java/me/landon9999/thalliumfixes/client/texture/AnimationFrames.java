package me.landon9999.thalliumfixes.client.texture;

import com.google.common.collect.MapMaker;
import it.unimi.dsi.fastutil.ints.IntArrays;
import it.unimi.dsi.fastutil.objects.ObjectOpenCustomHashSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public final class AnimationFrames {
    private static final Set<int[]> SHARED = Collections.newSetFromMap(new MapMaker().weakKeys().makeMap());

    private AnimationFrames() {
    }

    public static long deduplicate(List<TextureAtlasSprite> animatedSprites) {
        ObjectOpenCustomHashSet<int[]> pool = new ObjectOpenCustomHashSet<>(IntArrays.HASH_STRATEGY);
        long sharedBytes = 0;
        for (TextureAtlasSprite sprite : animatedSprites) {
            if (sprite.getClass() != TextureAtlasSprite.class &&
                    !sprite.getClass().getName().equals("buildcraft.energy.client.sprite.AtlasSpriteFluid")) continue;
            int count = sprite.getFrameCount();
            if (count < 2) continue;
            for (int i = 0; i < count; i++) {
                int[][] frame = sprite.getFrameTextureData(i);
                if (frame == null) continue;
                for (int level = 0; level < frame.length; level++) {
                    int[] pixels = frame[level];
                    if (pixels == null) continue;
                    int[] canonical = pool.addOrGet(pixels);
                    if (canonical != pixels) {
                        SHARED.add(canonical);
                        frame[level] = canonical;
                        sharedBytes += (long) pixels.length * Integer.BYTES;
                    }
                }
            }
        }
        return sharedBytes;
    }

    public static void detachSharedPixels(int[][] frame) {
        if (frame == null) return;
        for (int level = 0; level < frame.length; level++) {
            int[] pixels = frame[level];
            if (pixels != null && SHARED.contains(pixels)) {
                synchronized (frame) {
                    if (frame[level] == pixels) frame[level] = pixels.clone();
                }
            }
        }
    }
}
