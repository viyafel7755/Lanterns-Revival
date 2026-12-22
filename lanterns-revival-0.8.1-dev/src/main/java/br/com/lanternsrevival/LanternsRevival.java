package br.com.lanternsrevival;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import br.com.lanternsrevival.registry.ModItems;
import br.com.lanternsrevival.items.BlueLanternRingItem;
import br.com.lanternsrevival.network.NetworkHandler;
import br.com.lanternsrevival.corps.CorpsTheme;
import br.com.lanternsrevival.delivery.MeteorDelivery;
import br.com.lanternsrevival.oath.OathDisplay;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.Locale;
import java.util.ArrayList;
import java.util.List;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;

/** Standalone companion. First playable Blue Lantern / Hope test implementation. */
@Mod(LanternsRevival.MOD_ID)
public final class LanternsRevival {
    public static final String MOD_ID = "lanterns_revival";
    private static final String DATA_KEY = "lanterns_revival.affinity.";
    private static final String CHOSEN_KEY = "lanterns_revival.chosen";
    private static final String NOTICE_KEY = "lanterns_revival.notice_sent";
    private static final String BLUE_REWARD_KEY = "lanterns_revival.blue_reward_granted";
    private static final String BLUE_DELIVERY_STARTED = "lanterns_revival.blue_delivery_started";
    private static final String BLUE_DELIVERY_TICKS = "lanterns_revival.blue_delivery_ticks";
    private static final String BLUE_RING_DELIVERED = "lanterns_revival.blue_ring_delivered";
    private static final String BLUE_BATTERY_DELIVERED = "lanterns_revival.blue_battery_delivered";
    private static final String BLUE_RING_ACTIVE = "lanterns_revival.blue_ring_active";
    private static final int DELIVERY_FALLBACK_TICKS = 600;
    private static final int RECRUITMENT_THRESHOLD = 12;
    private static final int MIN_LEAD = 3;
    private static final String[][] CORPS = {
        {"green", "Tropa Verde", "Vontade"}, {"yellow", "Tropa Amarela", "Medo"},
        {"red", "Tropa Vermelha", "Raiva"}, {"blue", "Tropa Azul", "Esperança"},
        {"indigo", "Tropa Índigo", "Compaixão"}, {"star_sapphire", "Safiras Estrela", "Amor"},
        {"orange", "Tropa Laranja", "Avareza"}, {"black", "Tropa Negra", "Morte"},
        {"white", "Tropa Branca", "Vida"}, {"ultraviolet", "Tropa Ultravioleta", "Emoções ocultas"},
        {"gold", "Tropa Dourada", "Alegria"}
    };

    public LanternsRevival() {
        ModItems.ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModItems.CREATIVE_MODE_TABS.register(FMLJavaModLoadingContext.get().getModEventBus());
        MinecraftForge.EVENT_BUS.register(this);
        NetworkHandler.register();
    }

    /** Registers administrator-only commands used to test Lantern Corps recruitment. */
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("lanterns")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("escolher")
                        .executes(context -> chooseAutomatically(context.getSource().getPlayerOrException()))
                        .then(Commands.argument("tropa", StringArgumentType.word())
                                .suggests((context, builder) -> {
                                    for (String[] corps : CORPS) builder.suggest(corps[0]);
                                    builder.suggest("verde").suggest("amarela").suggest("vermelha")
                                            .suggest("azul").suggest("índigo").suggest("laranja")
                                            .suggest("negra").suggest("branca").suggest("ultravioleta")
                                            .suggest("dourada").suggest("safiras");
                                    return builder.buildFuture();
                                })
                                .executes(context -> chooseSpecific(
                                        context.getSource().getPlayerOrException(),
                                        StringArgumentType.getString(context, "tropa")))))
                .then(Commands.literal("resetar")
                        .executes(context -> resetBlueDelivery(context.getSource().getPlayerOrException()))));
    }

    /** Test helper: clears the Blue delivery and ring state so the delivery can be seen again. */
    private static int resetBlueDelivery(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        data.remove(BLUE_REWARD_KEY);
        data.remove(BLUE_DELIVERY_STARTED);
        data.remove(BLUE_DELIVERY_TICKS);
        data.remove(BLUE_RING_DELIVERED);
        data.remove(BLUE_BATTERY_DELIVERED);
        data.remove(BLUE_RING_ACTIVE);
        MeteorDelivery.clear(player.getUUID());
        OathDisplay.clear(player.getUUID());
        player.sendSystemMessage(Component.literal("§6[Lanterns Revival] §fEntrega da Tropa Azul reiniciada. Use /lanterns escolher azul para recebê-la de novo."));
        return 1;
    }

    private static int chooseAutomatically(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        int best = -1;
        List<String> candidates = new ArrayList<>();
        for (String[] corps : CORPS) {
            int score = data.getInt(DATA_KEY + corps[0]);
            if (score > best) {
                best = score;
                candidates.clear();
                candidates.add(corps[0]);
            } else if (score == best) {
                candidates.add(corps[0]);
            }
        }
        String selected = candidates.get(player.getRandom().nextInt(candidates.size()));
        if (best == 0) {
            player.sendSystemMessage(Component.literal("§7Nenhuma afinidade registrada: a tropa será sorteada para este teste."));
        } else if (candidates.size() > 1) {
            player.sendSystemMessage(Component.literal("§7Suas maiores afinidades estão empatadas: uma delas será sorteada."));
        }
        applyTestSelection(player, selected);
        return 1;
    }

    private static int chooseSpecific(ServerPlayer player, String requested) {
        String selected = normalizeCorps(requested);
        if (selected == null) {
            player.sendSystemMessage(Component.literal("§cTropa desconhecida. Use /lanterns escolher e escolha uma das sugestões."));
            return 0;
        }
        applyTestSelection(player, selected);
        return 1;
    }

    private static String normalizeCorps(String requested) {
        String value = requested.toLowerCase(Locale.ROOT);
        switch (value) {
            case "green": case "verde": return "green";
            case "yellow": case "amarela": case "amarelo": return "yellow";
            case "red": case "vermelha": case "vermelho": return "red";
            case "blue": case "azul": return "blue";
            case "indigo": case "índigo": return "indigo";
            case "star_sapphire": case "safiras": case "safira": return "star_sapphire";
            case "orange": case "laranja": return "orange";
            case "black": case "negra": case "preta": return "black";
            case "white": case "branca": case "branco": return "white";
            case "ultraviolet": case "ultravioleta": return "ultraviolet";
            case "gold": case "dourada": case "dourado": return "gold";
            default: return null;
        }
    }

    private static void applyTestSelection(ServerPlayer player, String selected) {
        CompoundTag data = player.getPersistentData();
        data.putString(CHOSEN_KEY, selected);
        data.putBoolean(NOTICE_KEY, true);
        String[] details = findCorps(selected);
        player.sendSystemMessage(Component.literal("§6[Lanterns Revival] §fComando de teste: você foi escolhido pela " + details[1] + " — " + details[2] + "!"));
        if ("blue".equals(selected)) {
            if (!data.getBoolean(BLUE_REWARD_KEY) && !data.getBoolean(BLUE_DELIVERY_STARTED)) {
                beginBlueDelivery(player);
            } else {
                player.sendSystemMessage(Component.literal("§bO conjunto Azul já foi entregue ou está a caminho."));
            }
            player.sendSystemMessage(Component.literal("§bPoderes disponíveis nesta versão: passiva de Esperança e liga/desliga do Anel Azul pela tecla V, após equipá-lo."));
        } else {
            player.sendSystemMessage(Component.literal("§7A seleção foi registrada. Os poderes e equipamentos desta Tropa ainda serão implementados; nesta versão, somente a Tropa Azul possui habilidades jogáveis."));
        }
    }

    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(attacker instanceof Player)) return;
        Player player = (Player) attacker;
        add(player, "green", 1); add(player, "red", 2); evaluate(player);
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer(); if (player == null) return;
        String blockId = event.getState().getBlock().getDescriptionId().toLowerCase();
        if (blockId.contains("ore") || blockId.contains("ancient_debris")) add(player, "orange", 2);
        else add(player, "green", 1);
        evaluate(player);
    }

    // Blue Corps: receiving healing represents hope; recruited Blue Lanterns receive 20% stronger healing.
    @SubscribeEvent
    public void onPlayerHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        add(player, "blue", 2);
        if ("blue".equals(player.getPersistentData().getString(CHOSEN_KEY))) event.setAmount(event.getAmount() * 1.20F);
        evaluate(player);
    }

    // Blue Corps defensive passive for the first playtest: 15% less incoming damage.
    @SubscribeEvent
    public void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        CompoundTag data = player.getPersistentData();
        if ("blue".equals(data.getString(CHOSEN_KEY))) event.setAmount(event.getAmount() * 0.85F);
    }

    private static void add(Player player, String corps, int amount) {
        CompoundTag data = player.getPersistentData(); String key = DATA_KEY + corps;
        data.putInt(key, Math.min(1000, data.getInt(key) + amount));
    }

    private static void evaluate(Player player) {
        CompoundTag data = player.getPersistentData(); if (data.getBoolean(NOTICE_KEY)) return;
        int best = 0, second = 0; String selected = null;
        for (String[] corps : CORPS) {
            int score = data.getInt(DATA_KEY + corps[0]);
            if (score > best) { second = best; best = score; selected = corps[0]; }
            else if (score > second) second = score;
        }
        if (best < RECRUITMENT_THRESHOLD || best - second < MIN_LEAD) return;
        data.putString(CHOSEN_KEY, selected); data.putBoolean(NOTICE_KEY, true);
        String[] details = findCorps(selected);
        player.sendSystemMessage(Component.literal("§6[Lanterns Revival] §fSeu caminho emocional foi reconhecido."));
        player.sendSystemMessage(Component.literal("§eA afinidade predominante: §f" + details[1] + " — " + details[2] + "."));
        if ("blue".equals(selected)) {
            player.sendSystemMessage(Component.literal("§bA Esperança fortalece você: cura recebida +20% e dano recebido -15%."));
            beginBlueDelivery(player);
        } else {
            player.sendSystemMessage(Component.literal("§7Você foi reconhecido pela " + details[1] + ". O conjunto dessa Tropa será entregue quando sua implementação estiver disponível."));
        }
    }


    /** The Blue ring and battery are earned only through recruitment; they are never crafted. */
    private static void beginBlueDelivery(Player player) {
        CompoundTag data = player.getPersistentData();
        if (data.getBoolean(BLUE_DELIVERY_STARTED) || data.getBoolean(BLUE_REWARD_KEY)) return;
        data.putBoolean(BLUE_DELIVERY_STARTED, true);
        data.putInt(BLUE_DELIVERY_TICKS, 0);

        ItemStack ring = new ItemStack(ModItems.BLUE_LANTERN_RING.get());
        BlueLanternRingItem.setEnergy(ring, BlueLanternRingItem.MAX_ENERGY);
        ItemStack battery = new ItemStack(ModItems.BLUE_LANTERN_BATTERY.get());
        MeteorDelivery.launch(player, List.of(
                new MeteorDelivery.Parcel("ring", ring, -0.45),
                new MeteorDelivery.Parcel("battery", battery, 0.45)));
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                SoundSource.PLAYERS, 0.9F, 1.25F);
        player.sendSystemMessage(Component.literal("§bUm brilho azul rasga o céu. O Anel e a Bateria estão caindo até você..."));
    }

    /** Called by the meteor delivery when a parcel finishes hovering in front of the player. */
    private static void onBlueParcelDelivered(Player player, String kind, ItemStack reward) {
        CompoundTag data = player.getPersistentData();
        boolean isRing = "ring".equals(kind);
        if (data.getBoolean(isRing ? BLUE_RING_DELIVERED : BLUE_BATTERY_DELIVERED)) return;
        giveOrDrop(player, reward);
        data.putBoolean(isRing ? BLUE_RING_DELIVERED : BLUE_BATTERY_DELIVERED, true);
        player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 0.8F, 1.55F);
        player.sendSystemMessage(Component.literal("§bA Esperança entregou "
                + (isRing ? "o Anel Azul." : "a Bateria Azul.")));
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        MeteorDelivery.clear(event.getEntity().getUUID());
        OathDisplay.clear(event.getEntity().getUUID());
    }

    /** Server tick: oath sequence, ring safety check and the meteor delivery. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        Player player = event.player;
        CompoundTag data = player.getPersistentData();

        OathDisplay.tick(player);

        // An active ring that left the Curios slot is switched off.
        if (data.getBoolean(BLUE_RING_ACTIVE) && player.tickCount > 40 && player.tickCount % 20 == 0
                && BlueLanternRingItem.findEquipped(player).isEmpty()) {
            deactivateBlueRing(player, "§7O Anel Azul foi desativado: ele saiu do slot de anel da Curios.");
        }

        if (!"blue".equals(data.getString(CHOSEN_KEY)) || !data.getBoolean(BLUE_DELIVERY_STARTED)
                || data.getBoolean(BLUE_REWARD_KEY)) return;

        data.putInt(BLUE_DELIVERY_TICKS, data.getInt(BLUE_DELIVERY_TICKS) + 1);
        MeteorDelivery.tick(player, CorpsTheme.BLUE, LanternsRevival::onBlueParcelDelivered);

        // Delivery items that are no longer part of a running delivery are removed.
        AABB searchArea = player.getBoundingBox().inflate(64.0);
        for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, searchArea, e ->
                e.getPersistentData().hasUUID(MeteorDelivery.OWNER_TAG)
                && e.getPersistentData().getUUID(MeteorDelivery.OWNER_TAG).equals(player.getUUID())
                && !MeteorDelivery.isTracked(player.getUUID(), e.getUUID()))) {
            item.discard();
        }

        // Recovery: if the delivery does not finish in 30 seconds, safely deliver the missing items.
        if (data.getInt(BLUE_DELIVERY_TICKS) >= DELIVERY_FALLBACK_TICKS) {
            MeteorDelivery.clear(player.getUUID());
            if (!data.getBoolean(BLUE_RING_DELIVERED)) {
                ItemStack ring = new ItemStack(ModItems.BLUE_LANTERN_RING.get());
                BlueLanternRingItem.setEnergy(ring, BlueLanternRingItem.MAX_ENERGY);
                giveOrDrop(player, ring);
                data.putBoolean(BLUE_RING_DELIVERED, true);
            }
            if (!data.getBoolean(BLUE_BATTERY_DELIVERED)) {
                giveOrDrop(player, new ItemStack(ModItems.BLUE_LANTERN_BATTERY.get()));
                data.putBoolean(BLUE_BATTERY_DELIVERED, true);
            }
        }

        if (data.getBoolean(BLUE_RING_DELIVERED) && data.getBoolean(BLUE_BATTERY_DELIVERED)) {
            data.putBoolean(BLUE_REWARD_KEY, true);
            data.remove(BLUE_DELIVERY_TICKS);
            player.sendSystemMessage(Component.literal("§bConjunto da Tropa Azul completo. Que a Esperança guie seu caminho!"));
        }
    }

    private static void giveOrDrop(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack)) {
            ItemEntity dropped = player.drop(stack, false);
            if (dropped != null) dropped.setPickUpDelay(0);
            player.sendSystemMessage(Component.literal("§eSeu inventário está cheio: o item foi deixado no chão aos seus pés."));
        }
    }

    /** Server-authoritative toggle requested by the V key. The ring must be equipped in Curios to be switched on. */
    public static void toggleBlueRingFromCurios(Player player) {
        if (player.level().isClientSide) return;
        CompoundTag data = player.getPersistentData();
        if (!"blue".equals(data.getString(CHOSEN_KEY))) {
            player.sendSystemMessage(Component.literal("§7Você ainda não foi escolhido pela Tropa Azul."));
            return;
        }
        if (data.getBoolean(BLUE_RING_ACTIVE)) {
            deactivateBlueRing(player, "§bAnel Azul desativado.");
            return;
        }
        ItemStack ring = BlueLanternRingItem.findEquipped(player);
        if (ring.isEmpty()) {
            player.sendSystemMessage(Component.literal("§7Equipe o Anel Azul no slot de anel da Curios para ativá-lo."));
            return;
        }
        int energy = BlueLanternRingItem.getEnergy(ring);
        if (energy < BlueLanternRingItem.ACTIVATION_COST) {
            player.sendSystemMessage(Component.literal("§cEnergia insuficiente! Recarregue o Anel Azul com a Bateria."));
            return;
        }
        BlueLanternRingItem.setEnergy(ring, energy - BlueLanternRingItem.ACTIVATION_COST);
        activateBlueRing(player);
    }

    private static void activateBlueRing(Player player) {
        player.getPersistentData().putBoolean(BLUE_RING_ACTIVE, true);
        player.sendSystemMessage(Component.literal("§bAnel Azul ativado! (" + BlueLanternRingItem.ACTIVATION_COST + " de energia consumidos)"));
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE,
                SoundSource.PLAYERS, 0.8F, 1.4F);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(),
                    player.getY() + player.getBbHeight() * 0.5, player.getZ(), 45, 0.65, 0.8, 0.65, 0.08);
        }
    }

    private static void deactivateBlueRing(Player player, String message) {
        player.getPersistentData().putBoolean(BLUE_RING_ACTIVE, false);
        player.sendSystemMessage(Component.literal(message));
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_DEACTIVATE,
                SoundSource.PLAYERS, 0.8F, 1.2F);
    }

    private static String[] findCorps(String id) { for (String[] corps : CORPS) if (corps[0].equals(id)) return corps; return CORPS[0]; }
}
