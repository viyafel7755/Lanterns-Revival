package br.com.lanternsrevival.registry;

import br.com.lanternsrevival.LanternsRevival;
import br.com.lanternsrevival.items.BlueLanternBatteryItem;
import br.com.lanternsrevival.items.BlueLanternRingItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registers the mod's items and its creative-mode tab. */
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, LanternsRevival.MOD_ID);

    public static final RegistryObject<Item> BLUE_LANTERN_RING = ITEMS.register(
            "blue_lantern_ring",
            () -> new BlueLanternRingItem(new Item.Properties())
    );

    public static final RegistryObject<Item> BLUE_LANTERN_BATTERY = ITEMS.register(
            "blue_lantern_battery",
            () -> new BlueLanternBatteryItem(new Item.Properties())
    );

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, LanternsRevival.MOD_ID);

    public static final RegistryObject<CreativeModeTab> LANTERNS_TAB = CREATIVE_MODE_TABS.register(
            "lanterns_tab",
            () -> CreativeModeTab.builder()
                    .title(Component.literal("Lanterns Revival"))
                    .icon(() -> new ItemStack(BLUE_LANTERN_RING.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(BLUE_LANTERN_RING.get());
                        output.accept(BLUE_LANTERN_BATTERY.get());
                    })
                    .build()
    );

    private ModItems() {}
}
