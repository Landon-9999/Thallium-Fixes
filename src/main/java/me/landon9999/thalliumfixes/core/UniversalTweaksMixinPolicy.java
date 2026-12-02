package me.landon9999.thalliumfixes.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.function.Predicate;

public final class UniversalTweaksMixinPolicy implements Predicate<String> {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/Mixin Ownership");
    private final Predicate<String> ownerAllowed;

    public UniversalTweaksMixinPolicy() {
        this(ThalliumFixesConfig::allowMixinConfig);
    }

    UniversalTweaksMixinPolicy(Predicate<String> ownerAllowed) {
        this.ownerAllowed = ownerAllowed;
    }

    @Override
    public boolean test(String mixin) {
        String owner;
        switch (mixin) {
            case "mod.acgaming.universaltweaks.bugfixes.world.chunksaving.mixin.UTChunkSavingMixin":
                owner = "mixins.thalliumfixes.server.json";
                break;
            case "mod.acgaming.universaltweaks.mods.astralsorcery.neromanticprime.mixin.FluidRarityEntryMixin":
            case "mod.acgaming.universaltweaks.mods.astralsorcery.neromanticprime.mixin.UTConfigurableFluidVeinDimensionsMixin":
                owner = "mixins.thalliumfixes.astralsorcery.json";
                break;
            case "mod.acgaming.universaltweaks.mods.bloodmagic.mixin.UTGenericHandlerMixin":
                owner = "mixins.thalliumfixes.bloodmagic.json";
                break;
            default:
                return true;
        }
        if (!ownerAllowed.test(owner)) return true;
        LOG.info("Rejecting duplicate Universal Tweaks mixin {}: owned by {}", mixin, owner);
        return false;
    }
}
