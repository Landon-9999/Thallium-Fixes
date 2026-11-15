package me.landon9999.thalliumfixes.client.smoothfont;

import java.nio.FloatBuffer;

public final class SmoothFontMatrixCache {
    private static final int MODELVIEW = 2982;
    private static final int PROJECTION = 2983;
    private static final ThreadLocal<State> STATE = new ThreadLocal<>();
    private static volatile boolean used;

    private SmoothFontMatrixCache() {}

    public static boolean copy(int parameter, FloatBuffer destination) {
        int bit = bit(parameter);
        if (bit == 0 || !used || destination.remaining() < 16 || destination.isReadOnly()) return false;
        State state = STATE.get();
        if (state == null || (state.valid & bit) == 0) return false;
        int offset = bit == 1 ? 0 : 16;
        int position = destination.position();
        for (int index = 0; index < 16; index++) {
            destination.put(position + index, state.matrices[offset + index]);
        }
        return true;
    }

    public static void capture(int parameter, FloatBuffer source) {
        int bit = bit(parameter);
        if (bit == 0 || source.remaining() < 16) return;
        State state = STATE.get();
        if (state == null) {
            state = new State();
            STATE.set(state);
        }
        int offset = bit == 1 ? 0 : 16;
        int position = source.position();
        for (int index = 0; index < 16; index++) {
            state.matrices[offset + index] = source.get(position + index);
        }
        state.valid |= bit;
        used = true;
    }

    public static void invalidate() {
        if (!used) return;
        State state = STATE.get();
        if (state != null) state.valid = 0;
    }

    private static int bit(int parameter) {
        return parameter == MODELVIEW ? 1 : parameter == PROJECTION ? 2 : 0;
    }

    private static final class State {
        private final float[] matrices = new float[32];
        private int valid;
    }
}
