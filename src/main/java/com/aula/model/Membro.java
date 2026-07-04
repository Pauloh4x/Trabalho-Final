package com.aula.model;

public abstract class Membro {
    private int id;
    private String nome;
    private String login;
    private String senha;
    private CategoriaMembro categoria;
    private int limiteItens;
    private boolean punido;

    public Membro(int id, String nome, String login, String senha, CategoriaMembro categoria) {
        this.id = id;
        this.nome = nome;
        this.login = login;
        this.senha = senha;
        this.categoria = categoria;
        this.limiteItens = categoria.getLimiteItens();
        this.punido = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }

    public CategoriaMembro getCategoria() { return categoria; }
    public void setCategoria(CategoriaMembro categoria) {
        this.categoria = categoria;
        this.limiteItens = categoria.getLimiteItens();
    }

    public int getLimiteItens() { return limiteItens; }

    public boolean isPunido() { return punido; }
    public void setPunido(boolean punido) { this.punido = punido; }

    public boolean podeEmprestar(int itensAtivos) {
        return !punido && itensAtivos < limiteItens;
    }

    @Override
    public String toString() {
        return "Membro{" + "id=" + id + ", nome='" + nome + "', categoria=" + categoria + '}';
    }
}
