package com.aula.dao;

import com.aula.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class EmprestimoDAO {
    private final Connection connection;
    private final ItemDAO itemDAO;
    private final MembroDAO membroDAO;

    public EmprestimoDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.itemDAO = new ItemDAO();
        this.membroDAO = new MembroDAO();
    }

    public void inserir(Emprestimo emprestimo) throws SQLException {
        String sql = "INSERT INTO EMPRESTIMO (ID_EMPRESTIMO, ID_MEMBRO, ID_ITEM, DATA_EMPRESTIMO, DATA_EXPIRACAO, DATA_DEVOLUCAO, QTD_RENOVACAO, ATIVO) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, emprestimo.getId());
            stmt.setInt(2, emprestimo.getMembro().getId());
            stmt.setInt(3, emprestimo.getItem().getId());
            stmt.setDate(4, java.sql.Date.valueOf(emprestimo.getDataEmprestimo()));
            stmt.setDate(5, java.sql.Date.valueOf(emprestimo.getDataExpiracao()));
            stmt.setDate(6, emprestimo.getDataDevolucao() != null ?
                    java.sql.Date.valueOf(emprestimo.getDataDevolucao()) : null);
            stmt.setInt(7, emprestimo.getQtdRenovacao());
            stmt.setInt(8, emprestimo.isAtivo() ? 1 : 0);
            stmt.executeUpdate();
        }
    }

    public List<Emprestimo> listarPorMembro(int idMembro) throws SQLException {
        List<Emprestimo> emprestimos = new ArrayList<>();
        String sql = "SELECT * FROM EMPRESTIMO WHERE ID_MEMBRO = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idMembro);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    emprestimos.add(mapearEmprestimo(rs));
                }
            }
        }
        return emprestimos;
    }

    public List<Emprestimo> listarAtivos() throws SQLException {
        List<Emprestimo> emprestimos = new ArrayList<>();
        String sql = "SELECT * FROM EMPRESTIMO WHERE ATIVO = 1";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                emprestimos.add(mapearEmprestimo(rs));
            }
        }
        return emprestimos;
    }

    public void atualizar(Emprestimo emprestimo) throws SQLException {
        String sql = "UPDATE EMPRESTIMO SET DATA_DEVOLUCAO = ?, QTD_RENOVACAO = ?, ATIVO = ?, DATA_EXPIRACAO = ? WHERE ID_EMPRESTIMO = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, emprestimo.getDataDevolucao() != null ?
                    java.sql.Date.valueOf(emprestimo.getDataDevolucao()) : null);
            stmt.setInt(2, emprestimo.getQtdRenovacao());
            stmt.setInt(3, emprestimo.isAtivo() ? 1 : 0);
            stmt.setDate(4, java.sql.Date.valueOf(emprestimo.getDataExpiracao()));
            stmt.setInt(5, emprestimo.getId());
            stmt.executeUpdate();
        }
    }

    private Emprestimo mapearEmprestimo(ResultSet rs) throws SQLException {
        int id = rs.getInt("ID_EMPRESTIMO");
        int idMembro = rs.getInt("ID_MEMBRO");
        int idItem = rs.getInt("ID_ITEM");
        LocalDate dataEmprestimo = rs.getDate("DATA_EMPRESTIMO").toLocalDate();
        LocalDate dataExpiracao = rs.getDate("DATA_EXPIRACAO").toLocalDate();
        LocalDate dataDevolucao = rs.getDate("DATA_DEVOLUCAO") != null ?
                rs.getDate("DATA_DEVOLUCAO").toLocalDate() : null;
        int qtdRenovacao = rs.getInt("QTD_RENOVACAO");
        boolean ativo = rs.getInt("ATIVO") == 1;

        Membro membro = membroDAO.buscarPorId(idMembro);
        if (membro == null) {
            membro = new MembroComum(idMembro, "Membro " + idMembro, "login", "senha");
        }

        Item item = itemDAO.buscarPorId(idItem);
        if (item == null) {
            item = new Livro(idItem, "Item " + idItem, "Desconhecido", 0, 0.0, 7);
        }

        Emprestimo emp = new Emprestimo(id, membro, item, dataEmprestimo, dataExpiracao);
        emp.setDataDevolucao(dataDevolucao);
        emp.setQtdRenovacao(qtdRenovacao);
        emp.setAtivo(ativo);

        return emp;
    }
}
