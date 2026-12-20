package br.com.lanternsrevival.network;

import br.com.lanternsrevival.LanternsRevival;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class NetworkHandler {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(LanternsRevival.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private NetworkHandler() {}

    public static void register() {
        CHANNEL.registerMessage(0, ActivateBlueRingPacket.class,
                (packet, buffer) -> {}, buffer -> new ActivateBlueRingPacket(),
                (packet, contextSupplier) -> {
                    net.minecraftforge.network.NetworkEvent.Context context = contextSupplier.get();
                    context.enqueueWork(() -> {
                        if (context.getSender() != null) {
                            LanternsRevival.activateBlueRingFromCurios(context.getSender());
                        }
                    });
                    context.setPacketHandled(true);
                });
    }
}
