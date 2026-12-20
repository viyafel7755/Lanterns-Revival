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
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import br.com.lanternsrevival.registry.ModItems;
import br.com.lanternsrevival.items.BlueLanternRingItem;
import br.com.lanternsrevival.network.NetworkHandler;
import top.theillusivec4.curios.api.CuriosApi;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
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
    private static final String DELIVERY_OWNER = "lanterns_revival.delivery_owner";
    private static final String DELIVERY_ITEM = "lanterns_revival.delivery_item";
    private static final String BLUE_REWARD_KEY = "lanterns_revival.blue_reward_granted";
    private static final String BLUE_DELIVERY_STARTED = "lanterns_revival.blue_delivery_started";
    private static final String BLUE_DELIVERY_TICKS = "lanterns_revival.blue_delivery_ticks";
    private static final String BLUE_RING_DELIVERED = "lanterns_revival.blue_ring_delivered";
    private static final String BLUE_BATTERY_DELIVERED = "lanterns_revival.blue_battery_delivered";
    private static final String BLUE_IMMUNITY_TICKS = "lanterns_revival.blue_immunity_ticks";
    private static final int DELIVERY_FALLBACK_TICKS = 200;
    private static final int RING_IMMUNITY_TICKS = 200;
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
                                        StringArgumentType.getString(context, "tropa"))))));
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
            player.sendSystemMessage(Component.literal("§bPoderes disponíveis nesta versão: passiva de Esperança e ativação do Anel Azul pela tecla V, após equipá-lo."));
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
        if (data.getInt(BLUE_IMMUNITY_TICKS) > 0) {
            event.setCanceled(true);
            return;
        }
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

        Vec3 origin = player.position().add(player.getLookAngle().scale(8.0)).add(0, 1.8, 0);
        spawnDeliveryItem(player, new ItemStack(ModItems.BLUE_LANTERN_RING.get()), origin, "ring");
        spawnDeliveryItem(player, new ItemStack(ModItems.BLUE_LANTERN_BATTERY.get()), origin.add(0, 0.7, 0), "battery");
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE,
                SoundSource.PLAYERS, 0.9F, 1.25F);
        player.sendSystemMessage(Component.literal("§bUm brilho azul surge à distância. O Anel e a Bateria estão vindo até você..."));
    }

    private static void spawnDeliveryItem(Player player, ItemStack stack, Vec3 position, String kind) {
        if (stack.getItem() instanceof BlueLanternRingItem) {
            BlueLanternRingItem.setEnergy(stack, BlueLanternRingItem.MAX_ENERGY);
        }
        ItemEntity entity = new ItemEntity(player.level(), position.x, position.y, position.z, stack);
        entity.setNoGravity(true);
        entity.setPickUpDelay(Integer.MAX_VALUE);
        entity.getPersistentData().putUUID(DELIVERY_OWNER, player.getUUID());
        entity.getPersistentData().putString(DELIVERY_ITEM, kind);
        player.level().addFreshEntity(entity);
    }

    /** Moves the two visible rewards to their owner and grants each exactly once. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        Player player = event.player;
        CompoundTag data = player.getPersistentData();

        int immunity = data.getInt(BLUE_IMMUNITY_TICKS);
        if (immunity > 0) data.putInt(BLUE_IMMUNITY_TICKS, immunity - 1);

        if (!"blue".equals(data.getString(CHOSEN_KEY)) || !data.getBoolean(BLUE_DELIVERY_STARTED)
                || data.getBoolean(BLUE_REWARD_KEY)) return;

        data.putInt(BLUE_DELIVERY_TICKS, data.getInt(BLUE_DELIVERY_TICKS) + 1);
        AABB searchArea = player.getBoundingBox().inflate(64.0);
        for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class, searchArea, e ->
                e.getPersistentData().hasUUID(DELIVERY_OWNER)
                && e.getPersistentData().getUUID(DELIVERY_OWNER).equals(player.getUUID()))) {
            String kind = item.getPersistentData().getString(DELIVERY_ITEM);
            boolean delivered = "ring".equals(kind) ? data.getBoolean(BLUE_RING_DELIVERED)
                    : "battery".equals(kind) && data.getBoolean(BLUE_BATTERY_DELIVERED);
            if (delivered || (!"ring".equals(kind) && !"battery".equals(kind))) {
                item.discard();
                continue;
            }

            Vec3 target = player.position().add(0, Math.max(0.8, player.getBbHeight() * 0.65), 0);
            Vec3 delta = target.subtract(item.position());
            if (delta.lengthSqr() < 1.15 * 1.15) {
                ItemStack reward = item.getItem().copy();
                item.discard();
                giveOrDrop(player, reward);
                if ("ring".equals(kind)) {
                    data.putBoolean(BLUE_RING_DELIVERED, true);
                } else {
                    data.putBoolean(BLUE_BATTERY_DELIVERED, true);
                }
                player.level().playSound(null, player.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                        SoundSource.PLAYERS, 0.8F, 1.55F);
                player.sendSystemMessage(Component.literal("§bA Esperança entregou "
                        + ("ring".equals(kind) ? "o Anel Azul." : "a Bateria Azul.")));
            } else {
                item.setDeltaMovement(delta.normalize().scale(0.42));
                item.hasImpulse = true;
                if (player.level() instanceof ServerLevel serverLevel && serverLevel.getGameTime() % 2 == 0) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD, item.getX(), item.getY(), item.getZ(),
                            2, 0.08, 0.08, 0.08, 0.005);
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, item.getX(), item.getY(), item.getZ(),
                            1, 0.04, 0.04, 0.04, 0.0);
                }
            }
        }

        // Recovery: if a reward entity unloads or disappears, safely deliver the missing item after 10 seconds.
        if (data.getInt(BLUE_DELIVERY_TICKS) >= DELIVERY_FALLBACK_TICKS) {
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

    /** Server-authoritative activation requested by the V key. The ring must be equipped in Curios. */
    public static void activateBlueRingFromCurios(Player player) {
        if (player.level().isClientSide) return;
        CompoundTag data = player.getPersistentData();
        if (!"blue".equals(data.getString(CHOSEN_KEY))) {
            player.sendSystemMessage(Component.literal("§7Você ainda não foi escolhido pela Tropa Azul."));
            return;
        }
        if (data.getInt(BLUE_IMMUNITY_TICKS) > 0) {
            player.sendSystemMessage(Component.literal("§bO Anel Azul já está ativo."));
            return;
        }
        final boolean[] foundRing = {false};
        CuriosApi.getCuriosInventory(player).ifPresent(handler ->
            handler.getStacksHandler("ring").ifPresent(slots -> {
                for (int i = 0; i < slots.getSlots(); i++) {
                    ItemStack ring = slots.getStacks().getStackInSlot(i);
                    if (ring.getItem() instanceof BlueLanternRingItem) {
                        foundRing[0] = true;
                        int energy = BlueLanternRingItem.getEnergy(ring);
                        if (energy < BlueLanternRingItem.ACTIVATION_COST) {
                            player.sendSystemMessage(Component.literal("§cEnergia insuficiente! Recarregue o Anel Azul com a Bateria."));
                            return;
                        }
                        BlueLanternRingItem.setEnergy(ring, energy - BlueLanternRingItem.ACTIVATION_COST);
                        activateBlueRing(player);
                        return;
                    }
                }
            })
        );
        if (!foundRing[0]) player.sendSystemMessage(Component.literal("§7Equipe o Anel Azul no slot de anel da Curios para ativá-lo."));
    }

    /** Activates the ring for 10 seconds after the V key request is validated. */
    private static void activateBlueRing(Player player) {
        player.getPersistentData().putInt(BLUE_IMMUNITY_TICKS, RING_IMMUNITY_TICKS);
        player.sendSystemMessage(Component.literal("§bAnel Azul ativado! Proteção por 10 segundos. (100 de energia consumidos)"));
        player.level().playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE,
                SoundSource.PLAYERS, 0.8F, 1.4F);
        if (player.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, player.getX(),
                    player.getY() + player.getBbHeight() * 0.5, player.getZ(), 45, 0.65, 0.8, 0.65, 0.08);
        }
    }

    private static String[] findCorps(String id) { for (String[] corps : CORPS) if (corps[0].equals(id)) return corps; return CORPS[0]; }
}
