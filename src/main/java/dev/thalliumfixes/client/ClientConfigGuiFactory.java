// SPDX-License-Identifier: LGPL-3.0-only
package dev.thalliumfixes.client;

import dev.thalliumfixes.client.biome.BiomeIdCache;
import dev.thalliumfixes.core.ClientFixesConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;

import java.util.Collections;
import java.util.Set;

public final class ClientConfigGuiFactory implements IModGuiFactory {
    @Override
    public void initialize(Minecraft minecraft) {
    }

    @Override
    public boolean hasConfigGui() {
        return true;
    }

    @Override
    public GuiScreen createConfigGui(GuiScreen parent) {
        return new GuiConfig(parent,
                new ConfigElement(ClientFixesConfig.configuration().getCategory("client")).getChildElements(),
                "thalliumfixes", false, true, "Thallium Fixes: Client") {
            @Override
            public void onGuiClosed() {
                super.onGuiClosed();
                ClientFixesConfig.configuration().save();
                ClientFixesConfig.reload();
                BiomeIdCache.clear();
            }
        };
    }

    @Override
    public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
        return Collections.emptySet();
    }
}
