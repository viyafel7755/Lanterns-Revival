package br.com.lanternsrevival.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

/** Blue ring. It is worn in Curios' ring slot and activated with V. */
public class BlueLanternRingItem extends Item {
    public static final String ENERGY = "BlueEnergy";
    public static final String MODE = "BlueMode";
    public static final int MAX_ENERGY = 1000;
    public static final int ACTIVATION_COST = 100;

    public BlueLanternRingItem(Properties properties) { super(properties.stacksTo(1)); }

    public static int getEnergy(ItemStack stack) {
        return stack.hasTag() && stack.getTag().contains(ENERGY)
                ? Math.max(0, Math.min(MAX_ENERGY, stack.getTag().getInt(ENERGY))) : MAX_ENERGY;
    }

    public static void setEnergy(ItemStack stack, int energy) {
        stack.getOrCreateTag().putInt(ENERGY, Math.max(0, Math.min(MAX_ENERGY, energy)));
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        int energy = getEnergy(stack);
        tooltip.add(Component.literal("§bTropa Azul — Esperança"));
        tooltip.add(Component.literal("§7Energia: " + energy + "/" + MAX_ENERGY));
        tooltip.add(Component.literal("§7Ativação: tecla V (custa " + ACTIVATION_COST + ")"));
        tooltip.add(Component.literal("§8Equipe no slot de anel da Curios."));
    }
}
