package me.landon9999.thalliumfixes.client.texture;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import java.awt.image.BufferedImage;

public final class TextureResolution {
    private static final int SIZE = 32;

    private TextureResolution() {
    }

    public static BufferedImage limit(TextureAtlasSprite sprite, BufferedImage image, boolean hasMetadata, int mipmapLevels) {
        int width = image.getWidth();
        if (width <= SIZE || sprite.getClass() != TextureAtlasSprite.class || mipmapLevels > 6) return image;
        String name = sprite.getIconName();
        int path = name.indexOf(':') + 1;
        if (!name.startsWith("items/", path) && !name.startsWith("blocks/", path)) return image;
        int height = image.getHeight();
        if (height % width != 0 || hasMetadata != (height > width)) return image;

        int frames = height / width;
        BufferedImage result = new BufferedImage(SIZE, frames * SIZE, BufferedImage.TYPE_INT_ARGB);
        int[] source = new int[width * width];
        int[] target = new int[SIZE * SIZE];
        for (int frame = 0; frame < frames; frame++) {
            image.getRGB(0, frame * width, width, width, source, 0, width);
            downsample(source, width, target);
            result.setRGB(0, frame * SIZE, SIZE, SIZE, target, 0, SIZE);
        }
        sprite.setIconWidth(SIZE);
        sprite.setIconHeight(SIZE);
        return result;
    }

    private static void downsample(int[] source, int width, int[] target) {
        long area = (long) width * width;
        for (int y = 0; y < SIZE; y++) {
            int top = y * width;
            int bottom = top + width;
            for (int x = 0; x < SIZE; x++) {
                int left = x * width;
                int right = left + width;
                long alpha = 0, red = 0, green = 0, blue = 0;
                for (int sy = top / SIZE; sy * SIZE < bottom; sy++) {
                    int dy = Math.min(bottom, (sy + 1) * SIZE) - Math.max(top, sy * SIZE);
                    for (int sx = left / SIZE; sx * SIZE < right; sx++) {
                        int dx = Math.min(right, (sx + 1) * SIZE) - Math.max(left, sx * SIZE);
                        int pixel = source[sy * width + sx];
                        int opacity = pixel >>> 24;
                        int weight = dx * dy;
                        if (opacity == 0) {
                            if (alpha != 0) continue;
                        } else {
                            if (alpha == 0) red = green = blue = 0;
                            weight *= opacity;
                            alpha += weight;
                        }
                        red += weight * (pixel >> 16 & 255);
                        green += weight * (pixel >> 8 & 255);
                        blue += weight * (pixel & 255);
                    }
                }
                long colorWeight = alpha == 0 ? area : alpha;
                target[y * SIZE + x] = (int) ((alpha + area / 2) / area) << 24 |
                        (int) ((red + colorWeight / 2) / colorWeight) << 16 |
                        (int) ((green + colorWeight / 2) / colorWeight) << 8 |
                        (int) ((blue + colorWeight / 2) / colorWeight);
            }
        }
    }
}
