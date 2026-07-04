package com.aula.model;

public class Periodico extends Item {

    public Periodico(int id, String titulo, String autor, int anoPublicacao, double multaDiaria, int validadeReserva) {
        super(id, titulo, autor, anoPublicacao, multaDiaria, validadeReserva, TipoItem.PERIODICO);
    }
}
