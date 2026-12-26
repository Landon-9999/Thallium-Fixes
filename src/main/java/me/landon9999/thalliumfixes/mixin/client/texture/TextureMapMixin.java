package me.landon9999.thalliumfixes.mixin.client.texture;

import me.landon9999.thalliumfixes.client.texture.AnimationFrames;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import org.apache.logging.log4j.LogManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(TextureMap.class)
public abstract class TextureMapMixin {
    @Shadow @Final private List<TextureAtlasSprite> listAnimatedSprites;

    @Inject(method = {"finishLoading", "loadTextureAtlas", "func_110571_b"}, remap = false, require = 0,
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/client/ForgeHooksClient;onTextureStitchedPost(Lnet/minecraft/client/renderer/texture/TextureMap;)V"))
    private void thalliumfixes$shareAnimationFrames(CallbackInfo ci) {
        if (listAnimatedSprites.isEmpty()) return;
        long bytes = AnimationFrames.deduplicate(listAnimatedSprites);
        if (bytes > 0) LogManager.getLogger("Thallium Fixes").info("Shared {} KiB of duplicate animation pixels", bytes / 1024);
    }
}
