package com.aula.model;

public class Monografia extends Item {

    public Monografia(int id, String titulo, String autor, int anoPublicacao, double multaDiaria, int validadeReserva) {
        super(id, titulo, autor, anoPublicacao, multaDiaria, validadeReserva, TipoItem.MONOGRAFIA);
    }
}
