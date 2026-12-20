package br.com.lanternsrevival.client;

import br.com.lanternsrevival.LanternsRevival;
import br.com.lanternsrevival.network.NetworkHandler;
import br.com.lanternsrevival.network.ActivateBlueRingPacket;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = LanternsRevival.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class BlueRingKeybind {
    public static KeyMapping ACTIVATE_RING;

    private BlueRingKeybind() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        ACTIVATE_RING = new KeyMapping("key.lanterns_revival.activate_blue_ring",
                InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.lanterns_revival");
        event.register(ACTIVATE_RING);
    }

    @Mod.EventBusSubscriber(modid = LanternsRevival.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ClientForgeEvents {
        private ClientForgeEvents() {}

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.END && ACTIVATE_RING != null) {
                while (ACTIVATE_RING.consumeClick()) {
                    NetworkHandler.CHANNEL.sendToServer(new ActivateBlueRingPacket());
                }
            }
        }
    }
}
