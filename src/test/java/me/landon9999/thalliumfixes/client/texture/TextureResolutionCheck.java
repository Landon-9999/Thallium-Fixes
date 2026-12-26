package me.landon9999.thalliumfixes.client.texture;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;

import java.awt.image.BufferedImage;

public final class TextureResolutionCheck extends TextureAtlasSprite {
    private TextureResolutionCheck() {
        super("test:items/custom");
    }

    public static void main(String[] args) {
        TextureAtlasSprite item = makeAtlasSprite(new ResourceLocation("test:items/icon"));
        BufferedImage strip = new BufferedImage(484, 968, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 968; y++) {
            for (int x = 0; x < 484; x++) strip.setRGB(x, y, y < 484 ? 0xff123456 : 0x88443322);
        }
        BufferedImage reduced = TextureResolution.limit(item, strip, true, 1);
        if (item.getIconWidth() != 32 || item.getIconHeight() != 32 || reduced.getWidth() != 32 || reduced.getHeight() != 64) {
            throw new AssertionError("Incorrect frame dimensions");
        }
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 32; x++) {
                if (reduced.getRGB(x, y) != (y < 32 ? 0xff123456 : 0x88443322)) throw new AssertionError("Frame bleed");
            }
        }

        BufferedImage fade = new BufferedImage(64, 128, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < 2; x++) {
                fade.setRGB(x, y, 0xffff0000);
                fade.setRGB(x, y + 64, 0x00ff0000);
            }
        }
        fade.setRGB(2, 64, 0x0000ff00);
        fade.setRGB(3, 65, 0x000000ff);
        BufferedImage transition = TextureResolution.limit(item, fade, true, 1);
        if (transition.getRGB(0, 0) != 0xffff0000 || transition.getRGB(0, 32) != 0x00ff0000
                || transition.getRGB(1, 32) != 0x00004040) throw new AssertionError("Transparent frame RGB");

        TextureAtlasSprite block = makeAtlasSprite(new ResourceLocation("test:blocks/stone"));
        BufferedImage square = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        square.setRGB(0, 0, 0xffff0000);
        square.setRGB(1, 0, 0x000000ff);
        square.setRGB(2, 0, 0x000000ff);
        square.setRGB(3, 1, 0x80ff0000);
        BufferedImage scaled = TextureResolution.limit(block, square, false, 5);
        if (scaled.getRGB(0, 0) != 0x40ff0000 || scaled.getRGB(1, 0) != 0x20ff0000 || scaled.getRGB(2, 0) != 0) {
            throw new AssertionError("Transparent border");
        }

        unchanged(block, scaled, false, 1);
        unchanged(item, new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), false, 1);
        unchanged(block, square, true, 1);
        unchanged(item, strip, false, 1);
        unchanged(item, new BufferedImage(64, 127, BufferedImage.TYPE_INT_ARGB), true, 1);
        unchanged(block, square, false, 7);
        unchanged(new TextureResolutionCheck(), square, false, 1);
        unchanged(makeAtlasSprite(new ResourceLocation("test:gui/menu")), square, false, 1);
    }

    private static void unchanged(TextureAtlasSprite sprite, BufferedImage image, boolean metadata, int levels) {
        sprite.setIconWidth(image.getWidth());
        sprite.setIconHeight(image.getHeight());
        if (TextureResolution.limit(sprite, image, metadata, levels) != image || sprite.getIconWidth() != image.getWidth()
                || sprite.getIconHeight() != image.getHeight()) throw new AssertionError(sprite.getIconName());
    }
}
