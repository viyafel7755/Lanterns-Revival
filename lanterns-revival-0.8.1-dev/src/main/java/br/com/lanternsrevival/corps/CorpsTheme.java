package br.com.lanternsrevival.corps;

import org.joml.Vector3f;

/**
 * Identidade visual e textual de uma Tropa: cor do anel e prefixo das linhas do juramento.
 * Hoje só a Tropa Azul está registrada; as demais tropas serão adicionadas aqui quando seus anéis existirem.
 */
public final class CorpsTheme {
    public static final CorpsTheme BLUE = new CorpsTheme("blue", 0x3B8EFF);

    private final String id;
    private final int color;

    private CorpsTheme(String id, int color) {
        this.id = id;
        this.color = color;
    }

    public String id() { return id; }

    /** Cor RGB do anel (0xRRGGBB). */
    public int color() { return color; }

    /** Cor no formato usado pelas partículas (componentes de 0 a 1). */
    public Vector3f colorVector() {
        return new Vector3f(((color >> 16) & 0xFF) / 255.0F, ((color >> 8) & 0xFF) / 255.0F, (color & 0xFF) / 255.0F);
    }

    /** Chave de idioma da linha do juramento (linhas de 1 a 4). */
    public String oathKey(int line) {
        return "oath.lanterns_revival." + id + "." + line;
    }
}
