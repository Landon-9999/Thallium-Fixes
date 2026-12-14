package me.landon9999.thalliumfixes.mixin.client.resolution;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.landon9999.thalliumfixes.client.texture.TextureResolution;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.IResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.awt.image.BufferedImage;

@Mixin(TextureAtlasSprite.class)
public abstract class TextureResolutionMixin {
    @ModifyExpressionValue(method = "loadSpriteFrames", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/texture/TextureUtil;readBufferedImage(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"))
    private BufferedImage thalliumfixes$limitResolution(BufferedImage image, IResource resource, int mipmapLevels) {
        return TextureResolution.limit((TextureAtlasSprite) (Object) this, image, resource.hasMetadata(), mipmapLevels);
    }
}
