package me.landon9999.thalliumfixes.compat.techreborn;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.discovery.ASMDataTable;
import net.minecraftforge.fml.common.discovery.ASMDataTable.ASMData;

import java.io.File;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public final class TileRegistrations {
    private static final String REGISTER_TILE = "reborncore.api.scriba.RegisterTile";
    private static final int TECH_REBORN_TILES = 16;

    private TileRegistrations() { }

    public static Map<ResourceLocation, Class<? extends TileEntity>> discover(ASMDataTable data, File source,
                                                                          String domain, ClassLoader loader) {
        Map<String, ResourceLocation> names = new TreeMap<>();
        int fromTechReborn = 0;
        for (ASMData entry : data.getAll(REGISTER_TILE)) {
            if (entry.getAnnotationInfo() == null || entry.getCandidate() == null) return null;
            Object name = entry.getAnnotationInfo().get("name");
            if (!(name instanceof String) || ((String) name).isEmpty()) return null;
            ResourceLocation id = new ResourceLocation(domain, (String) name);
            if (names.put(entry.getClassName(), id) != null) return null;
            if (source.equals(entry.getCandidate().getModContainer())) ++fromTechReborn;
        }
        if (fromTechReborn != TECH_REBORN_TILES) return null;
        if (hasUnindexedTiles(data, new ClassGraph())) return null;

        Map<ResourceLocation, Class<? extends TileEntity>> tiles = new LinkedHashMap<>();
        try {
            for (Map.Entry<String, ResourceLocation> entry : names.entrySet()) {
                Class<?> type = Class.forName(entry.getKey(), false, loader);
                if (!Modifier.isPublic(type.getModifiers()) || !TileEntity.class.isAssignableFrom(type)) return null;
                if (tiles.put(entry.getValue(), type.asSubclass(TileEntity.class)) != null) return null;
            }
        } catch (ClassNotFoundException | LinkageError unavailable) {
            return null;
        }
        return tiles;
    }

    static boolean hasUnindexedTiles(ASMDataTable data, ClassGraph graph) {
        Set<File> indexed = new HashSet<>();
        for (ASMData mod : data.getAll(Mod.class.getName())) {
            if (mod.getCandidate() != null) indexed.add(mod.getCandidate().getModContainer().getAbsoluteFile());
        }
        try (ScanResult remaining = graph.enableAnnotationInfo()
                .filterClasspathElements(path -> !indexed.contains(new File(path).getAbsoluteFile())).scan()) {
            return !remaining.getClassesWithAnnotation(REGISTER_TILE).isEmpty();
        }
    }
}
