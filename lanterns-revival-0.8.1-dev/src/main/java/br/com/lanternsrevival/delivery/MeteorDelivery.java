package br.com.lanternsrevival.delivery;

import br.com.lanternsrevival.corps.CorpsTheme;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

/**
 * Entrega em forma de meteoro: o item cai do céu com um rastro na cor da Tropa, para diante do jogador,
 * flutua por cerca de 1,5 segundo e só então é entregue.
 *
 * A queda é simulada por partículas (entidades de item são empurradas para fora de blocos e travariam
 * em terreno). O item real só surge no ponto de parada, que é verificado como livre.
 */
public final class MeteorDelivery {
    /** Marca nas entidades de item da entrega, usada para limpar entidades órfãs. */
    public static final String OWNER_TAG = "lanterns_revival.delivery_owner";

    private static final int HOVER_TICKS = 30;
    /** Duração do voo do meteoro até parar diante do jogador: 10 segundos. */
    private static final int FLIGHT_TICKS = 200;
    private static final double START_HEIGHT = 110.0;
    private static final double START_MIN_HORIZONTAL = 25.0;
    private static final double START_EXTRA_HORIZONTAL = 15.0;
    private static final int TRAIL_POINTS = 16;
    private static final double TRAIL_SPACING = 1.2;
    private static final double VIEW_RANGE_SQR = 300.0 * 300.0;
    private static final Map<UUID, List<Parcel>> ACTIVE = new HashMap<>();

    /** Quem recebe o item quando a entrega termina. */
    public interface Listener {
        void onDelivered(Player player, String kind, ItemStack stack);
    }

    /** Um item a ser entregue (anel ou bateria). */
    public static final class Parcel {
        private final String kind;
        private final ItemStack stack;
        private final double side;
        private Vec3 start = Vec3.ZERO;
        private Vec3 pos = Vec3.ZERO;
        private int age;
        private ItemEntity item;
        private boolean arrived;
        private int hover;

        /** @param side deslocamento lateral do ponto de parada (negativo = esquerda do jogador). */
        public Parcel(String kind, ItemStack stack, double side) {
            this.kind = kind;
            this.stack = stack;
            this.side = side;
        }
    }

    private MeteorDelivery() {}

    public static void launch(Player player, List<Parcel> parcels) {
        if (!(player.level() instanceof ServerLevel level)) return;
        RandomSource random = player.getRandom();
        for (Parcel parcel : parcels) {
            Vec3 target = hoverPoint(player, parcel.side);
            double angle = random.nextDouble() * Math.PI * 2.0;
            double horizontal = START_MIN_HORIZONTAL + random.nextDouble() * START_EXTRA_HORIZONTAL;
            double y = Math.min(target.y + START_HEIGHT, level.getMaxBuildHeight() - 4);
            parcel.start = new Vec3(target.x + Math.cos(angle) * horizontal, y, target.z + Math.sin(angle) * horizontal);
            parcel.pos = parcel.start;
            parcel.age = 0;
        }
        ACTIVE.put(player.getUUID(), new ArrayList<>(parcels));
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 0.7F, 0.6F);
    }

    public static void clear(UUID playerId) {
        ACTIVE.remove(playerId);
    }

    /** Indica se a entidade de item pertence a uma entrega em andamento deste jogador. */
    public static boolean isTracked(UUID playerId, UUID itemId) {
        List<Parcel> list = ACTIVE.get(playerId);
        if (list == null) return false;
        for (Parcel parcel : list) {
            if (parcel.item != null && parcel.item.getUUID().equals(itemId)) return true;
        }
        return false;
    }

    /** Avança as entregas do jogador em um tick do servidor. */
    public static void tick(Player player, CorpsTheme theme, Listener listener) {
        List<Parcel> list = ACTIVE.get(player.getUUID());
        if (list == null) return;
        if (!(player.level() instanceof ServerLevel level)) return;

        Iterator<Parcel> iterator = list.iterator();
        while (iterator.hasNext()) {
            Parcel parcel = iterator.next();
            Vec3 target = hoverPoint(player, parcel.side);
            if (!parcel.arrived) {
                // Voo por tempo fixo: sai do ponto inicial e chega ao ponto de parada em FLIGHT_TICKS,
                // começando rápido e desacelerando ao se aproximar do jogador.
                parcel.age++;
                double progress = Math.min(1.0, parcel.age / (double) FLIGHT_TICKS);
                double eased = 1.0 - (1.0 - progress) * (1.0 - progress);
                Vec3 previous = parcel.pos;
                parcel.pos = parcel.start.add(target.subtract(parcel.start).scale(eased));
                if (progress >= 1.0) {
                    arrive(level, theme, parcel, target, player);
                } else {
                    Vec3 move = parcel.pos.subtract(previous);
                    Vec3 direction = move.lengthSqr() < 1.0E-6 ? new Vec3(0.0, -1.0, 0.0) : move.normalize();
                    drawTrail(level, theme, parcel.pos, direction);
                }
            } else {
                ItemEntity item = parcel.item;
                if (item == null || item.isRemoved() || item.level() != player.level()) {
                    iterator.remove();
                    listener.onDelivered(player, parcel.kind, parcel.stack);
                    continue;
                }
                Vec3 toTarget = target.subtract(item.position());
                item.setDeltaMovement(toTarget.scale(0.35));
                item.hasImpulse = true;
                drawOrbit(level, theme, item.position(), parcel.hover);
                parcel.hover++;
                if (parcel.hover >= HOVER_TICKS) {
                    Vec3 where = item.position();
                    item.discard();
                    burst(level, theme, where);
                    iterator.remove();
                    listener.onDelivered(player, parcel.kind, parcel.stack);
                }
            }
        }
        if (list.isEmpty()) ACTIVE.remove(player.getUUID());
    }

    /** Ponto à frente do jogador onde o item para; recua se houver bloco no caminho. */
    private static Vec3 hoverPoint(Player player, double side) {
        Vec3 look = player.getLookAngle();
        Vec3 forward = new Vec3(look.x, 0.0, look.z);
        forward = forward.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : forward.normalize();
        Vec3 right = new Vec3(-forward.z, 0.0, forward.x);
        Level level = player.level();
        double[] distances = {2.6, 2.0, 1.5, 1.0};
        for (double distance : distances) {
            Vec3 point = player.getEyePosition().add(forward.scale(distance)).add(right.scale(side)).add(0.0, -0.35, 0.0);
            BlockPos blockPos = BlockPos.containing(point);
            if (level.getBlockState(blockPos).getCollisionShape(level, blockPos).isEmpty()) return point;
        }
        return player.getEyePosition().add(0.0, 0.9, 0.0).add(right.scale(side));
    }

    private static void arrive(ServerLevel level, CorpsTheme theme, Parcel parcel, Vec3 target, Player owner) {
        parcel.arrived = true;
        ItemEntity item = new ItemEntity(level, target.x, target.y, target.z, parcel.stack.copy());
        item.setNoGravity(true);
        item.setPickUpDelay(Integer.MAX_VALUE);
        item.setDeltaMovement(Vec3.ZERO);
        item.getPersistentData().putUUID(OWNER_TAG, owner.getUUID());
        level.addFreshEntity(item);
        parcel.item = item;
        level.playSound(null, BlockPos.containing(target), SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.PLAYERS, 0.5F, 1.7F);
        List<ServerPlayer> viewers = viewers(level, target);
        send(level, viewers, ParticleTypes.END_ROD, target, 30, 0.1, 0.1, 0.1, 0.18);
        send(level, viewers, new DustParticleOptions(theme.colorVector(), 1.8F), target, 25, 0.5, 0.5, 0.5, 0.0);
    }

    private static void drawTrail(ServerLevel level, CorpsTheme theme, Vec3 head, Vec3 direction) {
        List<ServerPlayer> viewers = viewers(level, head);
        DustParticleOptions dust = new DustParticleOptions(theme.colorVector(), 1.6F);
        for (int i = 0; i < TRAIL_POINTS; i++) {
            send(level, viewers, dust, head.subtract(direction.scale(i * TRAIL_SPACING)), 1, 0.06, 0.06, 0.06, 0.0);
        }
        send(level, viewers, ParticleTypes.END_ROD, head, 2, 0.1, 0.1, 0.1, 0.01);
    }

    private static void drawOrbit(ServerLevel level, CorpsTheme theme, Vec3 center, int tick) {
        List<ServerPlayer> viewers = viewers(level, center);
        DustParticleOptions dust = new DustParticleOptions(theme.colorVector(), 1.0F);
        for (int i = 0; i < 2; i++) {
            double angle = tick * 0.5 + i * Math.PI;
            send(level, viewers, dust, center.add(Math.cos(angle) * 0.4, 0.1, Math.sin(angle) * 0.4), 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    private static void burst(ServerLevel level, CorpsTheme theme, Vec3 where) {
        List<ServerPlayer> viewers = viewers(level, where);
        send(level, viewers, ParticleTypes.END_ROD, where, 25, 0.15, 0.15, 0.15, 0.15);
        send(level, viewers, new DustParticleOptions(theme.colorVector(), 1.5F), where, 20, 0.35, 0.35, 0.35, 0.0);
    }

    private static List<ServerPlayer> viewers(ServerLevel level, Vec3 near) {
        List<ServerPlayer> result = new ArrayList<>();
        for (ServerPlayer candidate : level.players()) {
            if (candidate.position().distanceToSqr(near) < VIEW_RANGE_SQR) result.add(candidate);
        }
        return result;
    }

    /** Envia a partícula com o limitador de distância desligado, para o meteoro ser visto de longe. */
    private static <T extends ParticleOptions> void send(ServerLevel level, List<ServerPlayer> viewers, T type, Vec3 at,
                                                         int count, double dx, double dy, double dz, double speed) {
        for (ServerPlayer viewer : viewers) {
            level.sendParticles(viewer, type, true, at.x, at.y, at.z, count, dx, dy, dz, speed);
        }
    }
}
