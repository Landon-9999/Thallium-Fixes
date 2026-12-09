package me.landon9999.thalliumfixes.client.thaumcraft;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class AspectTooltipPassCheck {
    private final AspectTooltipPassState pass = new AspectTooltipPassState();
    private final Object stack = new Object();
    private final Object tags = new Object();

    public static void main(String[] args) {
        new AspectTooltipPassCheck().check();
    }

    private List<String> layout(Object aspects) {
        pass.clear();
        List<String> lines = new ArrayList<>();
        lines.add("Title");
        String padding = new String("         ");
        pass.record(stack, lines, padding, aspects);
        lines.add(padding);
        return lines;
    }

    private Object icons(long ticket, Object eventStack, List<String> lines) {
        Object event = new Object();
        pass.post(ticket, event, eventStack, lines);
        pass.startIcons(event);
        Object result = pass.take(eventStack);
        pass.finish(event);
        return result;
    }

    private void check() {
        pass.frame(true);
        List<String> lines = layout(tags);
        lines.set(1, "\u00a77" + lines.get(1));
        List<String> jeiCopy = new ArrayList<>(lines);
        same(tags, icons(pass.beginDraw(stack, jeiCopy), stack, jeiCopy));
        same(null, icons(pass.beginDraw(stack, jeiCopy), stack, jeiCopy));

        lines = layout(tags);
        List<String> lookalike = Arrays.asList(lines.get(0), new String(lines.get(1)));
        same(null, icons(pass.beginDraw(stack, lookalike), stack, lookalike));
        lines = layout(tags);
        same(null, icons(pass.beginDraw(new Object(), lines), stack, lines));
        lines = layout(tags);
        same(null, icons(pass.beginDraw(stack, lines), new Object(), lines));
        lines = layout(tags);
        same(null, icons(pass.beginDraw(stack, lines), stack, Arrays.asList("Title", "    ", "     ")));

        lines = layout(tags);
        pass.beginDraw(stack, lines);
        same(null, icons(pass.beginDraw(stack, lines), stack, lines));
        lines = layout(tags);
        pass.clear();
        same(null, icons(pass.beginDraw(stack, lines), stack, lines));

        lines = layout(tags);
        long outerTicket = pass.beginDraw(stack, lines);
        Object otherTags = new Object();
        List<String> nested = layout(otherTags);
        same(otherTags, icons(pass.beginDraw(stack, nested), stack, nested));
        same(null, icons(outerTicket, stack, lines));

        lines = layout(tags);
        Object event = new Object();
        pass.post(pass.beginDraw(stack, lines), event, stack, lines);
        pass.startIcons(new Object());
        same(null, pass.take(stack));
        pass.finish(event);
        pass.startIcons(event);
        same(null, pass.take(stack));

        lines = layout(tags);
        pass.frame(false);
        pass.frame(true);
        same(null, icons(pass.beginDraw(stack, lines), stack, lines));
    }

    private static void same(Object expected, Object actual) {
        if (actual != expected) throw new AssertionError("unexpected tooltip aspect result");
    }
}
