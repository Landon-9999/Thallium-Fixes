package me.landon9999.thalliumfixes.mixin.client.roost;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Set;

@Pseudo
@Mixin(targets = "com.timwoodcreates.roost.proxy.ProxyClient", remap = false)
public abstract class RoostTextureReloadMixin {
    @Redirect(method = "lambda$loadComplete$0(Ljava/lang/String;)Z", at = @At(value = "INVOKE",
            target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z"))
    private static boolean thalliumfixes$isTextureLoaded(Set<?> stockTextures, Object textureName) {
        if (stockTextures.contains(textureName)) return true;
        TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();
        TextureAtlasSprite missing = atlas.getMissingSprite();
        return atlas.getAtlasSprite("roost:items/chicken/" + textureName) != missing
                && atlas.getAtlasSprite("roost:blocks/chicken/" + textureName) != missing;
    }
}
