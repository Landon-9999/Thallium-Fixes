package me.landon9999.thalliumfixes.client.thaumcraft;

import java.util.List;

public final class AspectTooltipPassState {
    private boolean inFrame;
    private long serial;
    private List<String> layout;
    private int index;
    private String padding;
    private String marker;
    private Object stack;
    private Object aspects;
    private Object background;
    private boolean drawing;

    public void frame(boolean active) {
        inFrame = active;
        clear();
    }

    void clear() {
        layout = null;
        padding = null;
        marker = null;
        stack = null;
        aspects = null;
        background = null;
        drawing = false;
    }

    public void record(Object stack, List<String> layout, String padding, Object aspects) {
        if (!inFrame) return;
        clear();
        ++serial;
        this.stack = stack;
        this.layout = layout;
        this.index = layout.size();
        this.padding = padding;
        this.aspects = aspects;
    }

    public long beginDraw(Object stack, List<String> lines) {
        if (layout == null) return 0;
        if (this.stack == stack && index < layout.size()) {
            String formatted = layout.get(index);
            if (formatted == padding || (formatted != null && formatted.length() == padding.length() + 2
                    && formatted.startsWith("\u00a77") && formatted.endsWith(padding))) {
                if (contains(lines, formatted)) {
                    marker = formatted;
                    layout = null;
                    padding = null;
                    return serial;
                }
            }
        }
        clear();
        return 0;
    }

    private boolean contains(List<String> lines, String needle) {
        if (index < lines.size() && lines.get(index) == needle) return true;
        for (int i = lines.size() - 1; i >= 0; i--) {
            if (lines.get(i) == needle) return true;
        }
        return false;
    }

    public void post(long ticket, Object event, Object stack, List<String> lines) {
        if (ticket != 0 && ticket == serial && marker != null && this.stack == stack && contains(lines, marker)) {
            background = event;
            marker = null;
        }
    }

    public void startIcons(Object event) {
        drawing = event == background && background != null;
    }

    public Object take(Object stack) {
        if (!drawing || this.stack != stack) return null;
        Object result = aspects;
        clear();
        return result;
    }

    public void finish(Object event) {
        if (background == event) clear();
    }
}
