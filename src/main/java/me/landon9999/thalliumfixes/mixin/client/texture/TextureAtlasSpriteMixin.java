package me.landon9999.thalliumfixes.mixin.client.texture;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import me.landon9999.thalliumfixes.client.texture.AnimationFrames;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.data.AnimationMetadataSection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TextureAtlasSprite.class)
public abstract class TextureAtlasSpriteMixin {
    @Shadow private AnimationMetadataSection animationMetadata;

    @ModifyReturnValue(method = "getFrameTextureData(I)[[I", at = @At("RETURN"))
    private int[][] thalliumfixes$detachSharedPixels(int[][] frame) {
        if (animationMetadata != null) AnimationFrames.detachSharedPixels(frame);
        return frame;
    }
}
