package br.com.lanternsrevival.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import java.util.List;

/** Blue ring. It is worn in Curios' ring slot and toggled on/off with V. */
public class BlueLanternRingItem extends Item {
    public static final String ENERGY = "BlueEnergy";
    public static final String MODE = "BlueMode";
    public static final int MAX_ENERGY = 10000;
    public static final int ACTIVATION_COST = 100;

    public BlueLanternRingItem(Properties properties) { super(properties.stacksTo(1)); }

    public static int getEnergy(ItemStack stack) {
        return stack.hasTag() && stack.getTag().contains(ENERGY)
                ? Math.max(0, Math.min(MAX_ENERGY, stack.getTag().getInt(ENERGY))) : MAX_ENERGY;
    }

    public static void setEnergy(ItemStack stack, int energy) {
        stack.getOrCreateTag().putInt(ENERGY, Math.max(0, Math.min(MAX_ENERGY, energy)));
    }

    /** Returns the Blue ring equipped in the Curios ring slot, or an empty stack when there is none. */
    public static ItemStack findEquipped(Player player) {
        final ItemStack[] found = {ItemStack.EMPTY};
        CuriosApi.getCuriosInventory(player).ifPresent(handler ->
            handler.getStacksHandler("ring").ifPresent(slots -> {
                for (int i = 0; i < slots.getSlots(); i++) {
                    ItemStack stack = slots.getStacks().getStackInSlot(i);
                    if (stack.getItem() instanceof BlueLanternRingItem) {
                        found[0] = stack;
                        return;
                    }
                }
            })
        );
        return found[0];
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        int energy = getEnergy(stack);
        tooltip.add(Component.literal("§bTropa Azul — Esperança"));
        tooltip.add(Component.literal("§7Energia: " + energy + "/" + MAX_ENERGY));
        tooltip.add(Component.literal("§7Liga/desliga: tecla V (ligar custa " + ACTIVATION_COST + ")"));
        tooltip.add(Component.literal("§8Equipe no slot de anel da Curios."));
    }
}
