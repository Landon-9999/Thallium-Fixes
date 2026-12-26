package me.landon9999.thalliumfixes.client.loadingtips;

import alexiil.mc.mod.load.json.EPosition;
import net.minecraft.client.gui.FontRenderer;

import java.util.List;
import java.util.function.IntUnaryOperator;

public final class LoadingTipLayout {
    public interface Target {
        void thalliumfixes$enableTipWrapping();
    }

    private FontRenderer font;
    private String text;
    private int wrapWidth;
    private List<String> lines;
    private int[] widths;

    public static boolean centered(EPosition position) {
        return position == EPosition.CENTER || position == EPosition.BOTTOM_CENTER || position == EPosition.TOP_CENTER;
    }

    static boolean canWrap(String text, int limit, IntUnaryOperator glyphWidth) {
        if (limit <= 0) return false;
        boolean bold = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\u00a7' && i + 1 < text.length()) {
                char code = Character.toLowerCase(text.charAt(++i));
                if (code == 'l') bold = true;
                else if (code == 'r' || "0123456789abcdef".indexOf(code) >= 0) bold = false;
            } else if (glyphWidth.applyAsInt(c) + (bold ? 1 : 0) > limit) {
                return false;
            }
        }
        return true;
    }

    public int draw(FontRenderer font, String text, float x, float y, int color, boolean shadow,
                    double width, double scale, double screenWidth) {
        double available = screenWidth * 0.9;
        if (width <= available) return font.drawString(text, x, y, color, shadow);

        int limit = (int) (available / scale);
        if (this.font != font || wrapWidth != limit || !text.equals(this.text)) {
            this.font = font;
            this.text = text;
            wrapWidth = limit;
            lines = canWrap(text, limit, c -> font.getCharWidth((char) c))
                    ? font.listFormattedStringToWidth(text.trim(), limit) : null;
            if (lines != null) {
                widths = new int[lines.size()];
                for (int i = 0; i < lines.size(); i++) widths[i] = font.getStringWidth(lines.get(i));
            }
        }
        if (lines == null) return font.drawString(text, x, y, color, shadow);

        float center = x + (float) (width / (2 * scale));
        int end = 0;
        for (int i = 0; i < lines.size(); i++) {
            float top = y - (lines.size() - 1 - i) * (font.FONT_HEIGHT + 1);
            end = font.drawString(lines.get(i), center - widths[i] * 0.5f, top, color, shadow);
        }
        return end;
    }
}
