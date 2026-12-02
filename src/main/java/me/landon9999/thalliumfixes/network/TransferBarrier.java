package me.landon9999.thalliumfixes.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import me.landon9999.thalliumfixes.client.jei.transfer.TransferInputGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.client.CPacketCustomPayload;
import net.minecraft.network.play.server.SPacketCustomPayload;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.FMLEventChannel;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class TransferBarrier {
    private static final String CHANNEL = "thallium:barrier1";
    private static final Object inboxLock = new Object();
    private static Object2LongOpenHashMap<NetHandlerPlayServer> inbox = new Object2LongOpenHashMap<>();
    private static Object2LongOpenHashMap<NetHandlerPlayServer> thisTick = new Object2LongOpenHashMap<>();

    private TransferBarrier() {
    }

    public static void register(Side side) {
        FMLEventChannel channel = NetworkRegistry.INSTANCE.newEventDrivenChannel(CHANNEL);
        channel.register(TransferBarrier.class);
        MinecraftForge.EVENT_BUS.register(TransferBarrier.class);
        if (side.isClient()) {
            channel.register(Client.class);
            MinecraftForge.EVENT_BUS.register(Client.class);
        }
    }

    @SideOnly(Side.CLIENT)
    public static boolean request(int windowId, int token) {
        NetHandlerPlayClient connection = Minecraft.getMinecraft().getConnection();
        if (connection == null || !connection.getNetworkManager().isChannelOpen()
            || !Boolean.TRUE.equals(connection.getNetworkManager().channel().attr(Client.SUPPORTED).get())) return false;
        PacketBuffer data = new PacketBuffer(Unpooled.buffer(Long.BYTES, Long.BYTES));
        data.writeInt(windowId);
        data.writeInt(token);
        connection.sendPacket(new CPacketCustomPayload(CHANNEL, data));
        return true;
    }

    @SubscribeEvent
    public static void onRequest(FMLNetworkEvent.ServerCustomPacketEvent event) {
        ByteBuf data = event.getPacket().payload();
        try {
            if (data.readableBytes() != Long.BYTES) return;
            long request = data.readLong();
            synchronized (inboxLock) {
                inbox.put((NetHandlerPlayServer) event.getHandler(), request);
            }
        } finally {
            data.release();
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            synchronized (inboxLock) {
                Object2LongOpenHashMap<NetHandlerPlayServer> empty = thisTick;
                thisTick = inbox;
                inbox = empty;
            }
        } else if (!thisTick.isEmpty()) {
            ObjectIterator<Object2LongMap.Entry<NetHandlerPlayServer>> it = thisTick.object2LongEntrySet().fastIterator();
            while (it.hasNext()) {
                Object2LongMap.Entry<NetHandlerPlayServer> entry = it.next();
                NetHandlerPlayServer connection = entry.getKey();
                long request = entry.getLongValue();
                if (!connection.getNetworkManager().isChannelOpen() || connection.player.openContainer == null
                    || connection.player.openContainer.windowId != (int) (request >>> 32)) continue;
                PacketBuffer data = new PacketBuffer(Unpooled.buffer(Integer.BYTES, Integer.BYTES));
                data.writeInt((int) request);
                connection.sendPacket(new SPacketCustomPayload(CHANNEL, data));
            }
            thisTick.clear();
        }
    }

    public static void serverStopped() {
        synchronized (inboxLock) {
            inbox.clear();
            thisTick.clear();
        }
    }

    @SideOnly(Side.CLIENT)
    public static final class Client {
        private static final AttributeKey<Boolean> SUPPORTED = AttributeKey.valueOf(CHANNEL);

        private Client() {
        }

        @SubscribeEvent
        public static void onRegistration(FMLNetworkEvent.CustomPacketRegistrationEvent<?> event) {
            if (event.getSide().isClient() && event.getRegistrations().contains(CHANNEL)) {
                event.getManager().channel().attr(SUPPORTED).set("REGISTER".equals(event.getOperation()));
            }
        }

        @SubscribeEvent
        public static void onReply(FMLNetworkEvent.ClientCustomPacketEvent event) {
            ByteBuf data = event.getPacket().payload();
            int token;
            try {
                if (data.readableBytes() != Integer.BYTES) return;
                token = data.readInt();
            } finally {
                data.release();
            }
            NetHandlerPlayClient connection = (NetHandlerPlayClient) event.getHandler();
            Minecraft mc = Minecraft.getMinecraft();
            mc.addScheduledTask(() -> {
                if (mc.getConnection() == connection) TransferInputGuard.acknowledge(token);
            });
        }
    }
}
