package com.aula.model;

import java.time.LocalDate;

public class Reserva implements Transacao {
    private int id;
    private Membro membro;
    private Item item;
    private LocalDate dataReserva;
    private StatusReserva status;

    public Reserva(int id, Membro membro, Item item, LocalDate dataReserva) {
        this.id = id;
        this.membro = membro;
        this.item = item;
        this.dataReserva = dataReserva;
        this.status = StatusReserva.ATIVA;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Membro getMembro() { return membro; }
    public void setMembro(Membro membro) { this.membro = membro; }

    public Item getItem() { return item; }
    public void setItem(Item item) { this.item = item; }

    public LocalDate getDataReserva() { return dataReserva; }
    public void setDataReserva(LocalDate dataReserva) { this.dataReserva = dataReserva; }

    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva status) { this.status = status; }

    public boolean isExpirada() {
        return status == StatusReserva.ATIVA &&
               LocalDate.now().isAfter(dataReserva.plusDays(item.getValidadeReserva()));
    }

    @Override
    public void processar() {
        this.status = StatusReserva.ATIVA;
        this.dataReserva = LocalDate.now();
    }

    @Override
    public void cancelar() {
        this.status = StatusReserva.CANCELADA;
    }

    @Override
    public void finalizar() {
        this.status = StatusReserva.CONCLUIDA;
    }

    @Override
    public String toString() {
        return "Reserva{" + "id=" + id + ", membro=" + membro.getNome() +
                ", item=" + item.getTitulo() + ", status=" + status + '}';
    }
}
