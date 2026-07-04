package com.aula.model;

public class MembroEspecial extends Membro {

    public MembroEspecial(int id, String nome, String login, String senha) {
        super(id, nome, login, senha, CategoriaMembro.ESPECIAL);
    }
}
