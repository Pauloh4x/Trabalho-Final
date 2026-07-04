package com.aula.dao;

import com.aula.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {
    private final Connection connection;

    public ItemDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public void inserir(Item item) throws SQLException {
        String sql = "INSERT INTO ITENS_ACERVO (ID_ITEM, TITULO, AUTOR, ANO_PUBLICACAO, MULTA_DIARIA, VALIDADE_RESERVA, TIPO) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, item.getId());
            stmt.setString(2, item.getTitulo());
            stmt.setString(3, item.getAutor());
            stmt.setInt(4, item.getAnoPublicacao());
            stmt.setDouble(5, item.getMultaDiaria());
            stmt.setInt(6, item.getValidadeReserva());
            stmt.setString(7, item.getTipo().name());
            stmt.executeUpdate();
        }
    }

    public Item buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM ITENS_ACERVO WHERE ID_ITEM = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearItem(rs);
                }
            }
        }
        return null;
    }

    public List<Item> listarTodos() throws SQLException {
        List<Item> itens = new ArrayList<>();
        String sql = "SELECT * FROM ITENS_ACERVO";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                itens.add(mapearItem(rs));
            }
        }
        return itens;
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM ITENS_ACERVO WHERE ID_ITEM = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public int contarTodos() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ITENS_ACERVO";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    public int proximoId() throws SQLException {
        String sql = "SELECT MAX(ID_ITEM) FROM ITENS_ACERVO";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) + 1;
            }
        }
        return 1;
    }

    private Item mapearItem(ResultSet rs) throws SQLException {
        int id = rs.getInt("ID_ITEM");
        String titulo = rs.getString("TITULO");
        String autor = rs.getString("AUTOR");
        int ano = rs.getInt("ANO_PUBLICACAO");
        double multa = rs.getDouble("MULTA_DIARIA");
        int validade = rs.getInt("VALIDADE_RESERVA");
        String tipo = rs.getString("TIPO");

        return switch (tipo) {
            case "LIVRO" -> new Livro(id, titulo, autor, ano, multa, validade);
            case "PERIODICO" -> new Periodico(id, titulo, autor, ano, multa, validade);
            case "MIDIA" -> new Midia(id, titulo, autor, ano, multa, validade);
            case "MONOGRAFIA" -> new Monografia(id, titulo, autor, ano, multa, validade);
            default -> throw new SQLException("Tipo desconhecido: " + tipo);
        };
    }
}
