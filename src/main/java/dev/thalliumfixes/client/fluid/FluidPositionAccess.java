// SPDX-License-Identifier: LGPL-3.0-only
package dev.thalliumfixes.client.fluid;

public final class FluidPositionAccess {
    private static final ClassValue<Boolean> SNAPSHOT_ACCESS = new ClassValue<Boolean>() {
        @Override
        protected Boolean computeValue(Class<?> type) {
            if (type.getName().equals("org.taumc.celeritas.impl.world.cloned.CeleritasBlockAccess")) {
                return true;
            }
            for (Class<?> contract : type.getInterfaces()) {
                if (get(contract)) return true;
            }
            Class<?> parent = type.getSuperclass();
            return parent != null && get(parent);
        }
    };

    private FluidPositionAccess() {
    }

    public static boolean canReuse(Object world) {
        return world != null && SNAPSHOT_ACCESS.get(world.getClass());
    }
}
