package com.aula.view;

import com.aula.controller.BibliotecaController;
import com.aula.model.Item;
import com.aula.model.Membro;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class ReservaController {
    @FXML
    private TableView<Item> itensTable;

    @FXML
    private TableColumn<Item, Integer> idColumn;

    @FXML
    private TableColumn<Item, String> tituloColumn;

    @FXML
    private TableColumn<Item, String> autorColumn;

    @FXML
    private TableColumn<Item, String> tipoColumn;

    @FXML
    private TableColumn<Item, Integer> validadeColumn;

    @FXML
    private Button reservarButton;

    @FXML
    private Button voltarButton;

    @FXML
    private Label resultadoLabel;

    private BibliotecaController controller;
    private Membro membroAtual;
    private Item itemSelecionado;

    public void setController(BibliotecaController controller) {
        this.controller = controller;
    }

    public void setMembro(Membro membro) {
        this.membroAtual = membro;
    }

    @FXML
    public void initialize() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        tituloColumn.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        autorColumn.setCellValueFactory(new PropertyValueFactory<>("autor"));
        tipoColumn.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        validadeColumn.setCellValueFactory(new PropertyValueFactory<>("validadeReserva"));

        if (reservarButton != null) {
            reservarButton.setOnAction(event -> realizarReserva());
        }
        if (voltarButton != null) {
            voltarButton.setOnAction(event -> voltar());
        }

        itensTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldVal, newVal) -> {
                    itemSelecionado = newVal;
                    reservarButton.setDisable(newVal == null);
                });
    }

    public void carregarItens() {
        ObservableList<Item> itens = FXCollections.observableArrayList(controller.listarItens());
        itensTable.setItems(itens);
    }

    private void realizarReserva() {
        if (itemSelecionado != null && membroAtual != null) {
            String resultado = controller.realizarReserva(membroAtual, itemSelecionado);
            resultadoLabel.setText(resultado);

            if (resultado.startsWith("SUCESSO")) {
                resultadoLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                carregarItens();
            } else {
                resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            }
        }
    }

    @FXML
    private void voltar() {
        Stage stage = (Stage) voltarButton.getScene().getWindow();
        DashboardController dc = (DashboardController) NavigationHelper.navigateWithController(
                stage, "/dashboard/dashboard.fxml", "Dashboard - Biblioteca");
        dc.setController(controller);
        dc.setMembro(membroAtual);
    }
}
