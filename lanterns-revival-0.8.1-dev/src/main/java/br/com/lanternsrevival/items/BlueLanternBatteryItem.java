package br.com.lanternsrevival.items;

import br.com.lanternsrevival.corps.CorpsTheme;
import br.com.lanternsrevival.oath.OathDisplay;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

/**
 * Reusable recharge cell for a Blue Lantern ring equipped in Curios.
 * Restores the ring to full energy and then needs 5 minutes before it can be used again.
 */
public class BlueLanternBatteryItem extends Item {
    public static final String NEXT_USE = "NextUseTick";
    public static final int COOLDOWN_TICKS = 6000; // 5 minutes

    public BlueLanternBatteryItem(Properties properties) { super(properties.stacksTo(1)); }

    private static long remainingTicks(ItemStack battery, Level level) {
        if (level == null || !battery.hasTag()) return 0L;
        return Math.max(0L, battery.getTag().getLong(NEXT_USE) - level.getGameTime());
    }

    private static String format(long ticks) {
        long seconds = (ticks + 19L) / 20L;
        return String.format("%d:%02d", seconds / 60L, seconds % 60L);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack battery = player.getItemInHand(hand);
        if (!level.isClientSide) {
            long remaining = remainingTicks(battery, level);
            if (remaining > 0L) {
                player.getCooldowns().addCooldown(this, (int) remaining);
                player.sendSystemMessage(Component.literal("§eA Bateria Azul ainda está recarregando: disponível em " + format(remaining) + "."));
                return InteractionResultHolder.sidedSuccess(battery, level.isClientSide);
            }
            ItemStack ring = BlueLanternRingItem.findEquipped(player);
            if (ring.isEmpty()) {
                player.sendSystemMessage(Component.literal("§7Equipe o Anel Azul no slot de anel da Curios e tente novamente."));
            } else if (BlueLanternRingItem.getEnergy(ring) >= BlueLanternRingItem.MAX_ENERGY) {
                player.sendSystemMessage(Component.literal("§bO Anel Azul já está com a carga máxima."));
            } else {
                int before = BlueLanternRingItem.getEnergy(ring);
                BlueLanternRingItem.setEnergy(ring, BlueLanternRingItem.MAX_ENERGY);
                battery.getOrCreateTag().putLong(NEXT_USE, level.getGameTime() + COOLDOWN_TICKS);
                player.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
                player.sendSystemMessage(Component.literal("§bBateria Azul: +" + (BlueLanternRingItem.MAX_ENERGY - before)
                        + " de energia (" + BlueLanternRingItem.MAX_ENERGY + "/" + BlueLanternRingItem.MAX_ENERGY + ")."));
                OathDisplay.start(player, CorpsTheme.BLUE);
            }
        }
        return InteractionResultHolder.sidedSuccess(battery, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§bCélula de energia da Tropa Azul"));
        tooltip.add(Component.literal("§7Recarrega por completo o anel equipado."));
        tooltip.add(Component.literal("§7Pode ser usada de novo após 5 minutos."));
        long remaining = remainingTicks(stack, level);
        if (remaining > 0L) tooltip.add(Component.literal("§eDisponível em " + format(remaining)));
        tooltip.add(Component.literal("§8Use com o anel no slot da Curios."));
    }
}
