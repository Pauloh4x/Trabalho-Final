package com.aula.model;

import java.time.LocalDate;

public class Emprestimo implements Transacao {
    private int id;
    private Membro membro;
    private Item item;
    private LocalDate dataEmprestimo;
    private LocalDate dataExpiracao;
    private LocalDate dataDevolucao;
    private int qtdRenovacao;
    private boolean ativo;

    public Emprestimo(int id, Membro membro, Item item, LocalDate dataEmprestimo, LocalDate dataExpiracao) {
        this.id = id;
        this.membro = membro;
        this.item = item;
        this.dataEmprestimo = dataEmprestimo;
        this.dataExpiracao = dataExpiracao;
        this.dataDevolucao = null;
        this.qtdRenovacao = 0;
        this.ativo = true;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Membro getMembro() { return membro; }
    public void setMembro(Membro membro) { this.membro = membro; }

    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }

    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public void setDataEmprestimo(LocalDate dataEmprestimo) { this.dataEmprestimo = dataEmprestimo; }

    public LocalDate getDataExpiracao() { return dataExpiracao; }
    public void setDataExpiracao(LocalDate dataExpiracao) { this.dataExpiracao = dataExpiracao; }

    public LocalDate getDataDevolucao() { return dataDevolucao; }
    public void setDataDevolucao(LocalDate dataDevolucao) { this.dataDevolucao = dataDevolucao; }

    public int getQtdRenovacao() { return qtdRenovacao; }
    public void setQtdRenovacao(int qtdRenovacao) { this.qtdRenovacao = qtdRenovacao; }

    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    public double calcularMulta() {
        if (dataDevolucao == null || !dataDevolucao.isAfter(dataExpiracao)) {
            return 0.0;
        }
        long diasAtraso = java.time.temporal.ChronoUnit.DAYS.between(dataExpiracao, dataDevolucao);
        return diasAtraso * item.getMultaDiaria();
    }

    @Override
    public void processar() {
        this.ativo = true;
        this.dataEmprestimo = LocalDate.now();
    }

    @Override
    public void cancelar() {
        this.ativo = false;
    }

    @Override
    public void finalizar() {
        this.ativo = false;
        this.dataDevolucao = LocalDate.now();
    }

    @Override
    public String toString() {
        return "Emprestimo{" + "id=" + id + ", membro=" + membro.getNome() +
                ", item=" + item.getTitulo() + ", ativo=" + ativo + '}';
    }
}
