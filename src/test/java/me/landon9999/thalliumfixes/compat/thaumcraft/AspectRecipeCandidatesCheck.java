package me.landon9999.thalliumfixes.compat.thaumcraft;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public final class AspectRecipeCandidatesCheck {
    public static void main(String[] args) {
        String iron = new String("ingot");
        String copper = new String("ingot");
        String[] outputs = {null, copper, iron, null, iron, copper, null};
        Integer[] keys = {0, 1, 2, 3, 4, 5, 6};
        AspectRecipeCandidates<Integer, String> index = new AspectRecipeCandidates<>(keys, k -> outputs[k]);
        expect(index.forOutput(iron), 0, 2, 3, 4, 6);
        expect(index.forOutput(copper), 0, 1, 3, 5, 6);
        expect(index.forOutput("absent"), 0, 3, 6);
        Iterator<Integer> parent = index.forOutput(iron);
        if (parent.next() != 0) throw new AssertionError("Missing leading unindexed recipe");
        expect(index.forOutput(copper), 0, 1, 3, 5, 6);
        expect(parent, 2, 3, 4, 6);

        outputs[0] = copper;
        outputs[3] = iron;
        outputs[6] = iron;
        List<Integer> live = new ArrayList<>();
        index.forOutput(iron).forEachRemaining(k -> { if (outputs[k] == iron) live.add(k); });
        if (!live.equals(Arrays.asList(2, 3, 4, 6))) throw new AssertionError(live);

        outputs[2] = copper;
        AspectRecipeCandidates<Integer, String> rebuilt = new AspectRecipeCandidates<>(keys, k -> outputs[k]);
        expect(rebuilt.forOutput(iron), 3, 4, 6);
        expect(rebuilt.forOutput(copper), 0, 1, 2, 5);
        expect(rebuilt.forOutput("absent"));
        checkStartupLifetime();
    }

    private static void checkStartupLifetime() {
        RuntimeException failure = new RuntimeException();
        try {
            AspectRecipes.registerItemAspects(() -> {
                AspectRecipeCandidates<?, ?> outer = AspectRecipes.startupIndex(Collections.emptySet());
                if (outer == null) throw new AssertionError("Index unavailable during registration");
                AspectRecipes.registerItemAspects(() -> {
                    if (outer == AspectRecipes.startupIndex(Collections.emptySet()))
                        throw new AssertionError("Nested registration reused an earlier recipe snapshot");
                });
                if (outer != AspectRecipes.startupIndex(Collections.emptySet()))
                    throw new AssertionError("Lost the outer snapshot after nested registration");
                throw failure;
            });
            throw new AssertionError("Registration failure swallowed");
        } catch (RuntimeException e) {
            if (e != failure) throw e;
        }
        if (AspectRecipes.startupIndex(Collections.emptySet()) != null)
            throw new AssertionError("Failed registration leaked a stale recipe snapshot");
    }

    private static void expect(Iterator<Integer> keys, Integer... expected) {
        List<Integer> actual = new ArrayList<>();
        keys.forEachRemaining(actual::add);
        if (!actual.equals(Arrays.asList(expected))) throw new AssertionError(actual);
    }
}
