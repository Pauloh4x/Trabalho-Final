package com.aula.model;

public interface Transacao {
    void processar();
    void cancelar();
    void finalizar();
}
