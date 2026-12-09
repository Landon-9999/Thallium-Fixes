package me.landon9999.thalliumfixes.client.thaumcraft;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IReloadableResourceManager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Optional;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import youyihj.zenutils.api.reload.ScriptReloadEvent;

import java.util.Iterator;
import java.util.Set;

public final class AspectRecipeIndex {
    private static volatile AspectRecipeCandidates<ResourceLocation, Item> active;
    private static boolean connected;
    private static boolean reloadingScripts;

    private AspectRecipeIndex() { }

    public static void register() {
        MinecraftForge.EVENT_BUS.register(AspectRecipeIndex.class);
        ((IReloadableResourceManager) Minecraft.getMinecraft().getResourceManager())
            .registerReloadListener(manager -> invalidate());
    }

    public static synchronized void invalidate() {
        active = null;
    }

    @SubscribeEvent
    public static synchronized void onConnect(FMLNetworkEvent.ClientConnectedToServerEvent event) {
        connected = true;
        active = null;
    }

    @SubscribeEvent
    public static synchronized void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        connected = false;
        reloadingScripts = false;
        active = null;
    }

    @Optional.Method(modid = "zenutils")
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static synchronized void beforeScriptReload(ScriptReloadEvent.Pre event) {
        reloadingScripts = true;
        active = null;
    }

    @Optional.Method(modid = "zenutils")
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static synchronized void afterScriptReload(ScriptReloadEvent.Post event) {
        reloadingScripts = false;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || active != null) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world != null && mc.player != null) rebuild();
    }

    private static synchronized void rebuild() {
        if (!connected || reloadingScripts) return;
        ResourceLocation[] keys = CraftingManager.REGISTRY.getKeys().toArray(new ResourceLocation[0]);
        active = new AspectRecipeCandidates<>(keys, AspectRecipeIndex::fixedOutput);
    }

    private static Item fixedOutput(ResourceLocation key) {
        IRecipe recipe = CraftingManager.REGISTRY.getObject(key);
        try {
            if (recipe == null || recipe.isDynamic()) return null;
            ItemStack output = recipe.getRecipeOutput();
            return output == null || output.isEmpty() ? null : output.getItem();
        } catch (RuntimeException unavailableOutput) {
            return null;
        }
    }

    public static Iterator<ResourceLocation> candidates(Set<ResourceLocation> keys, ItemStack output) {
        AspectRecipeCandidates<ResourceLocation, Item> index = active;
        if (index != null) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.isCallingFromMinecraftThread() && mc.world != null && mc.player != null) {
                if (index.size() == keys.size()) return index.forOutput(output.getItem());
                invalidate();
            }
        }
        return keys.iterator();
    }
}
