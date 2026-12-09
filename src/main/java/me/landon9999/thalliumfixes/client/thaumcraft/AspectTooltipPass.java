package me.landon9999.thalliumfixes.client.thaumcraft;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public final class AspectTooltipPass {
    private static final ThreadLocal<AspectTooltipPassState> LOCAL = ThreadLocal.withInitial(AspectTooltipPassState::new);

    private AspectTooltipPass() {}

    public static AspectTooltipPassState current() {
        return LOCAL.get();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void startLayout(ItemTooltipEvent event) {
        current().clear();
    }

    @SubscribeEvent
    public static void renderTick(TickEvent.RenderTickEvent event) {
        current().frame(event.phase == TickEvent.Phase.START);
    }
}
