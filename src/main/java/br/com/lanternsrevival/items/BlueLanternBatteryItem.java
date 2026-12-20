package br.com.lanternsrevival.items;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/** Single-use recharge cell for a Blue Lantern ring equipped in Curios. */
public class BlueLanternBatteryItem extends Item {
    private static final int RECHARGE_AMOUNT = 500;

    public BlueLanternBatteryItem(Properties properties) { super(properties.stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack battery = player.getItemInHand(hand);
        if (!level.isClientSide) {
            AtomicBoolean foundRing = new AtomicBoolean(false);
            AtomicBoolean recharged = new AtomicBoolean(false);
            CuriosApi.getCuriosInventory(player).ifPresent(handler ->
                handler.getStacksHandler("ring").ifPresent(slots -> {
                    for (int i = 0; i < slots.getSlots(); i++) {
                        ItemStack ring = slots.getStacks().getStackInSlot(i);
                        if (ring.getItem() instanceof BlueLanternRingItem) {
                            foundRing.set(true);
                            int before = BlueLanternRingItem.getEnergy(ring);
                            int after = Math.min(BlueLanternRingItem.MAX_ENERGY, before + RECHARGE_AMOUNT);
                            int restored = after - before;
                            if (restored > 0) {
                                BlueLanternRingItem.setEnergy(ring, after);
                                player.sendSystemMessage(Component.literal("§bBateria Azul: +" + restored + " de energia (" + after + "/" + BlueLanternRingItem.MAX_ENERGY + ")."));
                                if (!player.getAbilities().instabuild) battery.shrink(1);
                                recharged.set(true);
                            }
                            return;
                        }
                    }
                })
            );
            if (!foundRing.get()) player.sendSystemMessage(Component.literal("§7Equipe o Anel Azul no slot de anel da Curios e tente novamente."));
            else if (!recharged.get()) player.sendSystemMessage(Component.literal("§bO Anel Azul já está com a carga máxima."));
        }
        return InteractionResultHolder.sidedSuccess(battery, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("§bCélula de energia da Tropa Azul"));
        tooltip.add(Component.literal("§7Restaura até 500 unidades do anel equipado."));
        tooltip.add(Component.literal("§8Use com o anel no slot da Curios."));
    }
}
