package com.aula.dao;

import com.aula.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MembroDAO {
    private final Connection connection;

    public MembroDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public void inserir(Membro membro) throws SQLException {
        String sql = "INSERT INTO MEMBRO (ID_MEMBRO, NOME, LOGIN, SENHA, CATEGORIA, LIMITE_ITENS, PUNIDO) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, membro.getId());
            stmt.setString(2, membro.getNome());
            stmt.setString(3, membro.getLogin());
            stmt.setString(4, membro.getSenha());
            stmt.setString(5, membro.getCategoria().name());
            stmt.setInt(6, membro.getLimiteItens());
            stmt.setInt(7, membro.isPunido() ? 1 : 0);
            stmt.executeUpdate();
        }
    }

    public Membro buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM MEMBRO WHERE ID_MEMBRO = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearMembro(rs);
                }
            }
        }
        return null;
    }

    public Membro buscarPorLogin(String login) throws SQLException {
        String sql = "SELECT * FROM MEMBRO WHERE LOGIN = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, login);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearMembro(rs);
                }
            }
        }
        return null;
    }

    public List<Membro> listarTodos() throws SQLException {
        List<Membro> membros = new ArrayList<>();
        String sql = "SELECT * FROM MEMBRO";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                membros.add(mapearMembro(rs));
            }
        }
        return membros;
    }

    public void atualizar(Membro m) throws SQLException {
        String sql = "UPDATE MEMBRO SET NOME = ?, LOGIN = ?, SENHA = ?, CATEGORIA = ?, LIMITE_ITENS = ?, PUNIDO = ? WHERE ID_MEMBRO = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, m.getNome());
            stmt.setString(2, m.getLogin());
            stmt.setString(3, m.getSenha());
            stmt.setString(4, m.getCategoria().name());
            stmt.setInt(5, m.getLimiteItens());
            stmt.setInt(6, m.isPunido() ? 1 : 0);
            stmt.setInt(7, m.getId());
            stmt.executeUpdate();
        }
    }

    public void remover(int id) throws SQLException {
        String sql = "DELETE FROM MEMBRO WHERE ID_MEMBRO = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    private Membro mapearMembro(ResultSet rs) throws SQLException {
        int id = rs.getInt("ID_MEMBRO");
        String nome = rs.getString("NOME");
        String login = rs.getString("LOGIN");
        String senha = rs.getString("SENHA");
        String categoria = rs.getString("CATEGORIA");

        Membro membro = "ESPECIAL".equals(categoria)
                ? new MembroEspecial(id, nome, login, senha)
                : new MembroComum(id, nome, login, senha);
        membro.setPunido(rs.getInt("PUNIDO") == 1);

        return membro;
    }
}
