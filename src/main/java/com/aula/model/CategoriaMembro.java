package com.aula.model;

public enum CategoriaMembro {
    COMUM(2),
    ESPECIAL(5);

    private final int limiteItens;

    CategoriaMembro(int limiteItens) {
        this.limiteItens = limiteItens;
    }

    public int getLimiteItens() {
        return limiteItens;
    }
}
