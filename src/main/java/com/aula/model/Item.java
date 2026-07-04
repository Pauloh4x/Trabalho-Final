package com.aula.model;

public abstract class Item {
    private int id;
    private String titulo;
    private String autor;
    private int anoPublicacao;
    private double multaDiaria;
    private int validadeReserva;
    private TipoItem tipo;

    public Item(int id, String titulo, String autor, int anoPublicacao, double multaDiaria, int validadeReserva, TipoItem tipo) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.anoPublicacao = anoPublicacao;
        this.multaDiaria = multaDiaria;
        this.validadeReserva = validadeReserva;
        this.tipo = tipo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public int getAnoPublicacao() { return anoPublicacao; }
    public void setAnoPublicacao(int anoPublicacao) { this.anoPublicacao = anoPublicacao; }

    public double getMultaDiaria() { return multaDiaria; }
    public void setMultaDiaria(double multaDiaria) { this.multaDiaria = multaDiaria; }

    public int getValidadeReserva() { return validadeReserva; }
    public void setValidadeReserva(int validadeReserva) { this.validadeReserva = validadeReserva; }

    public TipoItem getTipo() { return tipo; }
    public void setTipo(TipoItem tipo) { this.tipo = tipo; }

    @Override
    public String toString() {
        return "Item{" + "id=" + id + ", titulo='" + titulo + "', autor='" + autor + "', tipo=" + tipo + '}';
    }
}
