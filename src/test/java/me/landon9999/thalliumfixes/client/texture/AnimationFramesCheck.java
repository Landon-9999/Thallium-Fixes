package me.landon9999.thalliumfixes.client.texture;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;

import java.util.Arrays;
import java.util.Collections;

public final class AnimationFramesCheck extends TextureAtlasSprite {
    private AnimationFramesCheck() {
        super("custom");
    }

    public static void main(String[] args) {
        TextureAtlasSprite first = makeAtlasSprite(new ResourceLocation("first"));
        TextureAtlasSprite second = makeAtlasSprite(new ResourceLocation("second"));
        TextureAtlasSprite custom = new AnimationFramesCheck();
        int[][] a = {{0, 31}, {7}};
        int[][] b = {{1, 0}, {8}};
        int[][] repeat = {{0, 31}, {7}};
        int[][] other = {{1, 0}, {9}};
        int[][] sparse = {{5, 6}, null};
        int[][] untouched = {{0, 31}, {7}};
        first.setFramesTextureData(Arrays.asList(a, b, repeat));
        second.setFramesTextureData(Arrays.asList(other, null, sparse));
        custom.setFramesTextureData(Arrays.asList(untouched, sparse));

        long bytes = AnimationFrames.deduplicate(Arrays.asList(first, second, custom));
        if (bytes != 20 || repeat[0] != a[0] || repeat[1] != a[1] || other[0] != b[0]) throw new AssertionError();
        if (a[0] == b[0] || b[1] == other[1] || untouched[0] == a[0]) throw new AssertionError();
        if (first.getFrameCount() != 3 || first.getFrameTextureData(1) != b || first.getFrameTextureData(2) != repeat
                || second.getFrameTextureData(1) != null || sparse[1] != null) throw new AssertionError();

        AnimationFrames.detachSharedPixels(a);
        a[0][0] = 42;
        a[1][0] = 43;
        if (repeat[0][0] != 0 || repeat[1][0] != 7) throw new AssertionError();
        int[] edited = a[0];
        AnimationFrames.detachSharedPixels(a);
        if (edited != a[0]) throw new AssertionError();
        int[] unique = other[1];
        AnimationFrames.detachSharedPixels(other);
        other[0][1] = 44;
        if (b[0][1] != 0 || other[1] != unique) throw new AssertionError();

        int[][] origin = {{3, 4}, {1}};
        int[][] retained = {{3, 4}, {1}};
        int[][] sibling = {{3, 4}, {1}};
        first.setFramesTextureData(Arrays.asList(origin, retained, sibling));
        if (AnimationFrames.deduplicate(Collections.singletonList(first)) != 24) throw new AssertionError();
        int[][] published = first.getFrameTextureData(1);
        AnimationFrames.detachSharedPixels(published);
        int[] level = published[0];
        AnimationFrames.detachSharedPixels(first.getFrameTextureData(0));
        published[1][0] = 8;
        level[0] = 9;
        if (first.getFrameTextureData(1)[0][0] != 9 || first.getFrameTextureData(1)[1][0] != 8
                || sibling[0][0] != 3 || sibling[1][0] != 1 || origin[0][0] != 3 || origin[1][0] != 1) {
            throw new AssertionError("Retained frame writes must stay local");
        }

        int[][] reload = {{0, 31}, {7}};
        first.setFramesTextureData(Arrays.asList(reload, sparse));
        if (AnimationFrames.deduplicate(Collections.singletonList(first)) != 0 || reload[0] == repeat[0]) throw new AssertionError();
    }
}
