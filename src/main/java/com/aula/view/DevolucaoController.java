package com.aula.view;

import com.aula.controller.BibliotecaController;
import com.aula.model.Emprestimo;
import com.aula.model.Membro;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class DevolucaoController {
    @FXML
    private TableView<Emprestimo> emprestimosTable;

    @FXML
    private TableColumn<Emprestimo, Integer> idColumn;

    @FXML
    private TableColumn<Emprestimo, String> itemColumn;

    @FXML
    private TableColumn<Emprestimo, String> dataEmprestimoColumn;

    @FXML
    private TableColumn<Emprestimo, String> dataExpiracaoColumn;

    @FXML
    private TableColumn<Emprestimo, Boolean> ativoColumn;

    @FXML
    private Button devolverButton;

    @FXML
    private Button voltarButton;

    @FXML
    private Label resultadoLabel;

    private BibliotecaController controller;
    private Membro membroAtual;

    public void setController(BibliotecaController controller) {
        this.controller = controller;
    }

    public void setMembro(Membro membro) {
        this.membroAtual = membro;
    }

    @FXML
    public void initialize() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        itemColumn.setCellValueFactory(cellData ->
                new javafx.beans.binding.StringBinding() {
                    @Override
                    protected String computeValue() {
                        return cellData.getValue().getItem().getTitulo();
                    }
                });
        dataEmprestimoColumn.setCellValueFactory(cellData ->
                new javafx.beans.binding.StringBinding() {
                    @Override
                    protected String computeValue() {
                        return cellData.getValue().getDataEmprestimo().format(formatter);
                    }
                });
        dataExpiracaoColumn.setCellValueFactory(cellData ->
                new javafx.beans.binding.StringBinding() {
                    @Override
                    protected String computeValue() {
                        return cellData.getValue().getDataExpiracao().format(formatter);
                    }
                });
        ativoColumn.setCellValueFactory(new PropertyValueFactory<>("ativo"));

        if (devolverButton != null) {
            devolverButton.setOnAction(event -> devolverItem());
        }
        if (voltarButton != null) {
            voltarButton.setOnAction(event -> voltar());
        }
    }

    public void carregarEmprestimos() {
        if (membroAtual != null) {
            ObservableList<Emprestimo> emprestimos =
                    FXCollections.observableArrayList(controller.getEmprestimosPorMembro(membroAtual.getId()));
            emprestimosTable.setItems(emprestimos);
        }
    }

    private void devolverItem() {
        Emprestimo selecionado = emprestimosTable.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            resultadoLabel.setText("Selecione um empréstimo!");
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c;");
            return;
        }

        String resultado = controller.devolverItem(selecionado);
        resultadoLabel.setText(resultado);

        if (resultado.startsWith("SUCESSO")) {
            resultadoLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
            carregarEmprestimos();
        } else {
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        }
    }

    @FXML
    private void voltar() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/dashboard/dashboard.fxml"));
            Parent root = loader.load();

            DashboardController dashboardController = loader.getController();
            dashboardController.setController(controller);
            dashboardController.setMembro(membroAtual);

            Stage stage = (Stage) voltarButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Dashboard - Biblioteca");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
