package com.aula.controller;

import com.aula.dao.*;
import com.aula.model.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BibliotecaController {
    private final MembroDAO membroDAO;
    private final ItemDAO itemDAO;
    private final EmprestimoDAO emprestimoDAO;
    private final ReservaDAO reservaDAO;

    private List<Membro> membros;
    private List<Item> itens;
    private List<Emprestimo> emprestimos;
    private List<Reserva> reservas;

    public BibliotecaController() {
        this.membroDAO = new MembroDAO();
        this.itemDAO = new ItemDAO();
        this.emprestimoDAO = new EmprestimoDAO();
        this.reservaDAO = new ReservaDAO();

        this.membros = new ArrayList<>();
        this.itens = new ArrayList<>();
        this.emprestimos = new ArrayList<>();
        this.reservas = new ArrayList<>();

        carregarDadosDoBanco();
    }

    private void carregarDadosDoBanco() {
        try {
            membros.addAll(membroDAO.listarTodos());
        } catch (SQLException e) {
            System.err.println("Erro ao carregar membros: " + e.getMessage());
        }
        try {
            itens.addAll(itemDAO.listarTodos());
        } catch (SQLException e) {
            System.err.println("Erro ao carregar itens: " + e.getMessage());
        }
        try {
            emprestimos.addAll(emprestimoDAO.listarAtivos());
        } catch (SQLException e) {
            System.err.println("Erro ao carregar emprestimos: " + e.getMessage());
        }
        try {
            reservas.addAll(reservaDAO.listarAtivas());
        } catch (SQLException e) {
            System.err.println("Erro ao carregar reservas: " + e.getMessage());
        }
    }

    public void adicionarMembro(Membro membro) {
        membros.add(membro);
        try {
            membroDAO.inserir(membro);
        } catch (SQLException e) {
            System.err.println("Erro ao salvar membro no banco: " + e.getMessage());
        }
    }

    public void atualizarMembro(Membro membro) {
        for (int i = 0; i < membros.size(); i++) {
            if (membros.get(i).getId() == membro.getId()) {
                membros.set(i, membro);
                break;
            }
        }
        try {
            membroDAO.atualizar(membro);
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar membro no banco: " + e.getMessage());
        }
    }

    public void removerMembro(Membro membro) {
        membros.remove(membro);
        try {
            membroDAO.remover(membro.getId());
        } catch (SQLException e) {
            System.err.println("Erro ao remover membro do banco: " + e.getMessage());
        }
    }

    public Membro buscarMembroPorId(int id) {
        return membros.stream()
                .filter(m -> m.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public Membro buscarMembroPorLogin(String login) {
        return membros.stream()
                .filter(m -> m.getLogin().equals(login))
                .findFirst()
                .orElse(null);
    }

    public void adicionarItem(Item item) {
        itens.add(item);
        try {
            itemDAO.inserir(item);
        } catch (SQLException e) {
            System.err.println("Erro ao salvar item no banco: " + e.getMessage());
        }
    }

    public void removerItem(Item item) {
        itens.remove(item);
        try {
            itemDAO.remover(item.getId());
        } catch (SQLException e) {
            System.err.println("Erro ao remover item do banco: " + e.getMessage());
        }
    }

    public Item buscarItemPorId(int id) {
        return itens.stream()
                .filter(i -> i.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public String realizarEmprestimo(Membro membro, Item item) {
        if (membro.isPunido()) {
            return "ERRO: Membro esta punido e nao pode realizar emprestimos.";
        }

        int emprestimosAtivos = (int) emprestimos.stream()
                .filter(e -> e.getMembro().getId() == membro.getId() && e.isAtivo())
                .count();

        if (!membro.podeEmprestar(emprestimosAtivos)) {
            return "ERRO: Membro atingiu o limite de " + membro.getLimiteItens() + " itens.";
        }

        boolean itemIndisponivel = emprestimos.stream()
                .anyMatch(e -> e.getItem().getId() == item.getId() && e.isAtivo());

        if (itemIndisponivel) {
            return "ERRO: Item ja esta emprestado.";
        }

        boolean itemReservado = reservas.stream()
                .anyMatch(r -> r.getItem().getId() == item.getId() &&
                        r.getStatus() == StatusReserva.ATIVA &&
                        r.getMembro().getId() != membro.getId());

        if (itemReservado) {
            return "ERRO: Item esta reservado por outro membro.";
        }

        int novoId = emprestimos.size() + 1;
        Emprestimo emprestimo = new Emprestimo(novoId, membro, item,
                LocalDate.now(), LocalDate.now().plusDays(14));
        emprestimo.processar();
        emprestimos.add(emprestimo);

        try {
            emprestimoDAO.inserir(emprestimo);
        } catch (SQLException e) {
            System.err.println("Erro ao salvar emprestimo no banco: " + e.getMessage());
        }

        return "SUCESSO: Emprestimo realizado! Data de expiracao: " + emprestimo.getDataExpiracao();
    }

    public String realizarReserva(Membro membro, Item item) {
        if (membro.isPunido()) {
            return "ERRO: Membro esta punido e nao pode realizar reservas.";
        }

        boolean itemReservado = reservas.stream()
                .anyMatch(r -> r.getItem().getId() == item.getId() &&
                        r.getStatus() == StatusReserva.ATIVA);

        if (itemReservado) {
            return "ERRO: Item ja esta reservado.";
        }

        int novoId = reservas.size() + 1;
        Reserva reserva = new Reserva(novoId, membro, item, LocalDate.now());
        reserva.processar();
        reservas.add(reserva);

        try {
            reservaDAO.inserir(reserva);
        } catch (SQLException e) {
            System.err.println("Erro ao salvar reserva no banco: " + e.getMessage());
        }

        return "SUCESSO: Reserva realizada! Valida por " + item.getValidadeReserva() + " dias.";
    }

    public String cancelarReserva(Reserva reserva) {
        if (reserva.getStatus() != StatusReserva.ATIVA) {
            return "ERRO: Reserva ja foi cancelada ou finalizada.";
        }

        reserva.cancelar();

        try {
            reservaDAO.atualizar(reserva);
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar reserva no banco: " + e.getMessage());
        }

        return "SUCESSO: Reserva cancelada com sucesso!";
    }

    public String devolverItem(Emprestimo emprestimo) {
        if (!emprestimo.isAtivo()) {
            return "ERRO: Emprestimo ja foi finalizado.";
        }

        emprestimo.finalizar();
        double multa = emprestimo.calcularMulta();

        try {
            emprestimoDAO.atualizar(emprestimo);
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar emprestimo no banco: " + e.getMessage());
        }

        if (multa > 0) {
            return "SUCESSO: Item devolvido. Multa: R$ " + String.format("%.2f", multa);
        }
        return "SUCESSO: Item devolvido sem multa.";
    }

    public String renovarEmprestimo(Emprestimo emprestimo) {
        if (!emprestimo.isAtivo()) {
            return "ERRO: Emprestimo ja foi finalizado.";
        }

        int maxRenovacoes = 2;
        if (emprestimo.getQtdRenovacao() >= maxRenovacoes) {
            return "ERRO: Limite de renovacoes atingido (" + maxRenovacoes + " vezes).";
        }

        emprestimo.setQtdRenovacao(emprestimo.getQtdRenovacao() + 1);
        emprestimo.setDataExpiracao(emprestimo.getDataExpiracao().plusDays(14));

        try {
            emprestimoDAO.atualizar(emprestimo);
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar emprestimo no banco: " + e.getMessage());
        }

        return "SUCESSO: Renovado! Nova data de expiracao: " + emprestimo.getDataExpiracao()
                + " (renovacao " + emprestimo.getQtdRenovacao() + "/" + maxRenovacoes + ")";
    }

    public void aplicarPenalidades() {
        emprestimos.stream()
                .filter(e -> e.isAtivo() && e.getDataDevolucao() == null &&
                        LocalDate.now().isAfter(e.getDataExpiracao()))
                .forEach(e -> {
                    e.getMembro().setPunido(true);
                    try {
                        membroDAO.atualizar(e.getMembro());
                    } catch (SQLException ex) {
                        System.err.println("Erro ao atualizar penalidade: " + ex.getMessage());
                    }
                });
    }

    public void limparReservasExpiradas() {
        reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.ATIVA && r.isExpirada())
                .forEach(r -> {
                    r.cancelar();
                    try {
                        reservaDAO.atualizar(r);
                    } catch (SQLException e) {
                        System.err.println("Erro ao atualizar reserva: " + e.getMessage());
                    }
                });
    }

    public List<Emprestimo> getEmprestimosAtivos() {
        return emprestimos.stream()
                .filter(Emprestimo::isAtivo)
                .collect(Collectors.toList());
    }

    public List<Reserva> getReservasAtivas() {
        return reservas.stream()
                .filter(r -> r.getStatus() == StatusReserva.ATIVA)
                .collect(Collectors.toList());
    }

    public Membro autenticar(String login, String senha) {
        return membros.stream()
                .filter(m -> m.getLogin().equals(login) && m.getSenha().equals(senha))
                .findFirst()
                .orElse(null);
    }

    public List<Item> listarItens() {
        return new ArrayList<>(itens);
    }

    public List<Membro> listarMembros() {
        return new ArrayList<>(membros);
    }

    public boolean isItemDisponivel(Item item) {
        boolean emprestado = emprestimos.stream()
                .anyMatch(e -> e.getItem().getId() == item.getId() && e.isAtivo());
        if (emprestado) return false;

        boolean reservado = reservas.stream()
                .anyMatch(r -> r.getItem().getId() == item.getId() && r.getStatus() == StatusReserva.ATIVA);
        return !reservado;
    }

    public List<Emprestimo> getEmprestimosPorMembro(int idMembro) {
        return emprestimos.stream()
                .filter(e -> e.getMembro().getId() == idMembro)
                .collect(Collectors.toList());
    }

    public List<Reserva> getReservasPorMembro(int idMembro) {
        return reservas.stream()
                .filter(r -> r.getMembro().getId() == idMembro)
                .collect(Collectors.toList());
    }
}
