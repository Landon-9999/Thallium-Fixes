package me.landon9999.thalliumfixes.mixin.client.resourcepacks;

import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.ResourcePackRepository;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ResourcePackRepository.Entry.class)
public abstract class ResourcePackRepositoryEntryMixin {
    @Shadow private ResourceLocation locationTexturePackIcon;

    @Inject(method = "bindTexturePackIcon", at = @At("HEAD"), cancellable = true)
    private void thalliumfixes$bindCachedIcon(TextureManager textures, CallbackInfo ci) {
        if (locationTexturePackIcon == null) return;
        if (textures.getTexture(locationTexturePackIcon) == null) {
            locationTexturePackIcon = null;
            return;
        }
        textures.bindTexture(locationTexturePackIcon);
        ci.cancel();
    }
}
