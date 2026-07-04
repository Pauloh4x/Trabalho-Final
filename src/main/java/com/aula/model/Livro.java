package com.aula.model;

public class Livro extends Item {

    public Livro(int id, String titulo, String autor, int anoPublicacao, double multaDiaria, int validadeReserva) {
        super(id, titulo, autor, anoPublicacao, multaDiaria, validadeReserva, TipoItem.LIVRO);
    }
}
