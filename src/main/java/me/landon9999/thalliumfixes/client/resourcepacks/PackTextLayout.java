package me.landon9999.thalliumfixes.client.resourcepacks;

import net.minecraft.client.gui.FontRenderer;

import java.util.List;

public final class PackTextLayout {
    private static final int WIDTH = 157;
    private static int fontRevision;

    private final int revision = fontRevision;
    private final FontRenderer font;
    private final boolean unicode;
    private final boolean bidi;
    private final String name;
    private final String description;
    private final String title;
    private final List<String> lines;

    public PackTextLayout(FontRenderer font, String name, String description) {
        this.font = font;
        this.unicode = font.getUnicodeFlag();
        this.bidi = font.getBidiFlag();
        this.name = name;
        this.description = description;
        this.title = font.getStringWidth(name) <= WIDTH ? name
                : font.trimStringToWidth(name, WIDTH - font.getStringWidth("...")) + "...";
        this.lines = font.listFormattedStringToWidth(description, WIDTH);
    }

    public static void invalidateFonts() {
        fontRevision++;
    }

    public boolean matches(FontRenderer font, String name, String description) {
        return revision == fontRevision && this.font == font && unicode == font.getUnicodeFlag()
                && bidi == font.getBidiFlag() && this.name.equals(name) && this.description.equals(description);
    }

    public void draw(int x, int y) {
        font.drawStringWithShadow(title, x + 34, y + 1, 0xffffff);
        for (int i = 0; i < 2 && i < lines.size(); i++) {
            font.drawStringWithShadow(lines.get(i), x + 34, y + 12 + 10 * i, 0x808080);
        }
    }
}
