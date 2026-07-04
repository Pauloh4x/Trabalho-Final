package com.aula.dao;

import com.aula.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservaDAO {
    private final Connection connection;
    private final ItemDAO itemDAO;
    private final MembroDAO membroDAO;

    public ReservaDAO() {
        this.connection = DatabaseConnection.getInstance().getConnection();
        this.itemDAO = new ItemDAO();
        this.membroDAO = new MembroDAO();
    }

    public void inserir(Reserva reserva) throws SQLException {
        String sql = "INSERT INTO RESERVA (ID_RESERVA, ID_MEMBRO, ID_ITEM, DATA_RESERVA, STATUS) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, reserva.getId());
            stmt.setInt(2, reserva.getMembro().getId());
            stmt.setInt(3, reserva.getItem().getId());
            stmt.setDate(4, java.sql.Date.valueOf(reserva.getDataReserva()));
            stmt.setString(5, reserva.getStatus().name());
            stmt.executeUpdate();
        }
    }

    public List<Reserva> listarPorMembro(int idMembro) throws SQLException {
        List<Reserva> reservas = new ArrayList<>();
        String sql = "SELECT * FROM RESERVA WHERE ID_MEMBRO = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, idMembro);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    reservas.add(mapearReserva(rs));
                }
            }
        }
        return reservas;
    }

    public List<Reserva> listarAtivas() throws SQLException {
        List<Reserva> reservas = new ArrayList<>();
        String sql = "SELECT * FROM RESERVA WHERE STATUS = 'ATIVA'";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                reservas.add(mapearReserva(rs));
            }
        }
        return reservas;
    }

    public void atualizar(Reserva reserva) throws SQLException {
        String sql = "UPDATE RESERVA SET STATUS = ? WHERE ID_RESERVA = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, reserva.getStatus().name());
            stmt.setInt(2, reserva.getId());
            stmt.executeUpdate();
        }
    }

    private Reserva mapearReserva(ResultSet rs) throws SQLException {
        int id = rs.getInt("ID_RESERVA");
        int idMembro = rs.getInt("ID_MEMBRO");
        int idItem = rs.getInt("ID_ITEM");
        LocalDate dataReserva = rs.getDate("DATA_RESERVA").toLocalDate();
        String status = rs.getString("STATUS");

        Membro membro = membroDAO.buscarPorId(idMembro);
        if (membro == null) {
            membro = new MembroComum(idMembro, "Membro " + idMembro, "login", "senha");
        }

        Item item = itemDAO.buscarPorId(idItem);
        if (item == null) {
            item = new Livro(idItem, "Item " + idItem, "Desconhecido", 0, 0.0, 7);
        }

        Reserva reserva = new Reserva(id, membro, item, dataReserva);
        reserva.setStatus(StatusReserva.valueOf(status));

        return reserva;
    }
}
