package me.landon9999.thalliumfixes.compat.musictriggers;

public final class PendingAdvancementsCheck {
    public static void main(String[] args) {
        PendingAdvancements<String> events = new PendingAdvancements<>();
        events.add("story/mine_diamond");
        events.add("recipes/diamond_pickaxe");
        events.beginSelection();
        if (!events.consume("story/mine_diamond"::equals)) throw new AssertionError("Later recipe masked advancement");
        if (events.consume("story/mine_diamond"::equals)) throw new AssertionError("Repeated advancement");
        events.add("nether/root");
        events.beginSelection();
        if (events.consume("nether/root"::equals)) throw new AssertionError("Channels saw different event batches");
        events.finishSelection();

        events.beginSelection();
        if (events.consume("recipes/diamond_pickaxe"::equals)) throw new AssertionError("Stale recipe survived newer events");
        if (!events.consume("nether/root"::equals)) throw new AssertionError("Mid-selection event lost");
        events.finishSelection();
        events.add("story/enter_the_end");
        events.beginSelection();
        events.finishSelection();
        events.beginSelection();
        if (!events.consume("story/enter_the_end"::equals)) throw new AssertionError("Latest unmatched event lost");
        events.add("end/root");
        events.clear();
        events.beginSelection();
        if (events.consume(id -> true)) throw new AssertionError("Disconnected world's event leaked");
    }
}
