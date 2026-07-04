package com.aula.model;

public class Midia extends Item {

    public Midia(int id, String titulo, String autor, int anoPublicacao, double multaDiaria, int validadeReserva) {
        super(id, titulo, autor, anoPublicacao, multaDiaria, validadeReserva, TipoItem.MIDIA);
    }
}
