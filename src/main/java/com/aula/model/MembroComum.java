package com.aula.model;

public class MembroComum extends Membro {

    public MembroComum(int id, String nome, String login, String senha) {
        super(id, nome, login, senha, CategoriaMembro.COMUM);
    }
}
