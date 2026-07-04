package com.aula;

import com.aula.controller.BibliotecaController;
import com.aula.dao.DatabaseConnection;
import com.aula.dao.ItemDAO;
import com.aula.dao.MembroDAO;
import com.aula.model.*;
import com.aula.view.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.sql.SQLException;

public class Main extends Application {
    private BibliotecaController controller;

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void start(Stage stage) throws Exception {
        DatabaseConnection.getInstance();

        MembroDAO membroDAO = new MembroDAO();
        ItemDAO itemDAO = new ItemDAO();

        boolean dbVazio = false;
        try {
            dbVazio = membroDAO.listarTodos().isEmpty();
        } catch (SQLException e) {
            dbVazio = true;
        }

        if (dbVazio) {
            dadosDemo(membroDAO, itemDAO);
        }

        controller = new BibliotecaController();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login/login.fxml"));
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        loginController.setController(controller);

        Scene scene = new Scene(root, 1000, 800);
        stage.setTitle("Sistema de Biblioteca");
        stage.setScene(scene);
        stage.setMinWidth(700);
        stage.setMinHeight(500);
        stage.show();
    }

    private void dadosDemo(MembroDAO membroDAO, ItemDAO itemDAO) {
        try {
            membroDAO.inserir(new MembroComum(1, "Joao Silva", "joao", "123"));
            membroDAO.inserir(new MembroComum(2, "Maria Santos", "maria", "456"));
            membroDAO.inserir(new MembroEspecial(3, "Prof. Carlos", "carlos", "789"));

            itemDAO.inserir(new Livro(1, "Java: Como Programar", "Paul Deitel", 2023, 5.0, 7));
            itemDAO.inserir(new Livro(2, "Design Patterns", "Gang of Four", 2020, 3.5, 14));
            itemDAO.inserir(new Periodico(3, "Revista Java World", "Editora Tech", 2024, 2.0, 3));
            itemDAO.inserir(new Midia(4, "DVD Tutorial Java", "Oracle", 2022, 4.0, 5));
            itemDAO.inserir(new Monografia(5, "Tese: Padroes de Projeto", "Prof. Ana", 2021, 6.0, 10));

            System.out.println("Dados demo inseridos com sucesso!");
        } catch (SQLException e) {
            System.err.println("Erro ao inserir dados demo: " + e.getMessage());
        }
    }
}
