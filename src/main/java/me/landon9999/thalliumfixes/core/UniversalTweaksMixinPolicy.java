package me.landon9999.thalliumfixes.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

public final class UniversalTweaksMixinPolicy implements Predicate<String> {
    private static final Logger LOG = LogManager.getLogger("Thallium Fixes/Mixin Ownership");
    private static final Map<String, Fix> OWNERS = new HashMap<>();

    static {
        OWNERS.put("mod.acgaming.universaltweaks.bugfixes.world.chunksaving.mixin.UTChunkSavingMixin", Fix.QUEUE_CHUNK_SAVING);
        OWNERS.put("mod.acgaming.universaltweaks.mods.astralsorcery.neromanticprime.mixin.FluidRarityEntryMixin", Fix.ASTRAL_SORCERY);
        OWNERS.put("mod.acgaming.universaltweaks.mods.astralsorcery.neromanticprime.mixin.UTConfigurableFluidVeinDimensionsMixin", Fix.ASTRAL_SORCERY);
        OWNERS.put("mod.acgaming.universaltweaks.mods.bloodmagic.mixin.UTGenericHandlerMixin", Fix.BLOOD_MAGIC);
    }

    private final Predicate<String> ownerAllowed;

    public UniversalTweaksMixinPolicy() {
        this(ThalliumFixesConfig::allowMixinConfig);
    }

    UniversalTweaksMixinPolicy(Predicate<String> ownerAllowed) {
        this.ownerAllowed = ownerAllowed;
    }

    static boolean overlaps(Fix fix) {
        return OWNERS.containsValue(fix);
    }

    @Override
    public boolean test(String mixin) {
        Fix owner = OWNERS.get(mixin);
        if (owner == null || !ownerAllowed.test(owner.config)) return true;
        LOG.info("Rejecting duplicate Universal Tweaks mixin {}: owned by {}", mixin, owner.config);
        return false;
    }
}
