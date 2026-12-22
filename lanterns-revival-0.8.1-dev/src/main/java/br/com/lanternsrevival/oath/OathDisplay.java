package br.com.lanternsrevival.oath;

import br.com.lanternsrevival.corps.CorpsTheme;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Mostra o juramento da Tropa na barra de ação (logo acima da barra de itens), uma linha por vez. */
public final class OathDisplay {
    private static final int LINES = 4;
    private static final int TICKS_PER_LINE = 40;
    private static final Map<UUID, State> ACTIVE = new HashMap<>();

    private static final class State {
        final CorpsTheme theme;
        int tick;
        State(CorpsTheme theme) { this.theme = theme; }
    }

    private OathDisplay() {}

    public static void start(Player player, CorpsTheme theme) {
        ACTIVE.put(player.getUUID(), new State(theme));
    }

    public static void clear(UUID playerId) {
        ACTIVE.remove(playerId);
    }

    /** Chamado a cada tick do servidor para o jogador. */
    public static void tick(Player player) {
        State state = ACTIVE.get(player.getUUID());
        if (state == null || !(player instanceof ServerPlayer serverPlayer)) return;
        if (state.tick % TICKS_PER_LINE == 0) {
            int line = state.tick / TICKS_PER_LINE;
            if (line >= LINES) {
                ACTIVE.remove(player.getUUID());
                return;
            }
            Style style = Style.EMPTY.withColor(TextColor.fromRgb(state.theme.color()));
            serverPlayer.displayClientMessage(Component.translatable(state.theme.oathKey(line + 1)).withStyle(style), true);
        }
        state.tick++;
    }
}
