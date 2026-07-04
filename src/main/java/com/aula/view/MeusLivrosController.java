package com.aula.view;

import com.aula.controller.BibliotecaController;
import com.aula.model.Emprestimo;
import com.aula.model.Membro;
import com.aula.model.Reserva;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;

public class MeusLivrosController {
    @FXML private TableView<Emprestimo> emprestimosTable;
    @FXML private TableColumn<Emprestimo, Integer> empIdColumn;
    @FXML private TableColumn<Emprestimo, String> empItemColumn;
    @FXML private TableColumn<Emprestimo, String> empDataEmpColumn;
    @FXML private TableColumn<Emprestimo, String> empDataExpColumn;
    @FXML private TableColumn<Emprestimo, Integer> empRenovacaoColumn;
    @FXML private TableColumn<Emprestimo, Boolean> empAtivoColumn;

    @FXML private TableView<Reserva> reservasTable;
    @FXML private TableColumn<Reserva, Integer> resIdColumn;
    @FXML private TableColumn<Reserva, String> resItemColumn;
    @FXML private TableColumn<Reserva, String> resDataColumn;
    @FXML private TableColumn<Reserva, String> resStatusColumn;

    @FXML private Button renovarButton;
    @FXML private Button devolverButton;
    @FXML private Button cancelarReservaButton;
    @FXML private Button voltarButton;
    @FXML private Label resultadoLabel;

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
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        empIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        empItemColumn.setCellValueFactory(c -> new javafx.beans.binding.StringBinding() {
            @Override protected String computeValue() {
                return c.getValue().getItem().getTitulo();
            }
        });
        empDataEmpColumn.setCellValueFactory(c -> new javafx.beans.binding.StringBinding() {
            @Override protected String computeValue() {
                return c.getValue().getDataEmprestimo().format(fmt);
            }
        });
        empDataExpColumn.setCellValueFactory(c -> new javafx.beans.binding.StringBinding() {
            @Override protected String computeValue() {
                return c.getValue().getDataExpiracao().format(fmt);
            }
        });
        empRenovacaoColumn.setCellValueFactory(new PropertyValueFactory<>("qtdRenovacao"));
        empAtivoColumn.setCellValueFactory(new PropertyValueFactory<>("ativo"));

        resIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        resItemColumn.setCellValueFactory(c -> new javafx.beans.binding.StringBinding() {
            @Override protected String computeValue() {
                return c.getValue().getItem().getTitulo();
            }
        });
        resDataColumn.setCellValueFactory(c -> new javafx.beans.binding.StringBinding() {
            @Override protected String computeValue() {
                return c.getValue().getDataReserva().format(fmt);
            }
        });
        resStatusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        if (renovarButton != null) {
            renovarButton.setOnAction(event -> renovarEmprestimo());
        }
        if (devolverButton != null) {
            devolverButton.setOnAction(event -> devolverItem());
        }
        if (cancelarReservaButton != null) {
            cancelarReservaButton.setOnAction(event -> cancelarReserva());
        }
        if (voltarButton != null) {
            voltarButton.setOnAction(event -> voltar());
        }
    }

    public void carregarDados() {
        if (membroAtual == null) return;

        ObservableList<Emprestimo> emps =
                FXCollections.observableArrayList(controller.getEmprestimosPorMembro(membroAtual.getId()));
        emprestimosTable.setItems(emps);

        ObservableList<Reserva> ress =
                FXCollections.observableArrayList(controller.getReservasPorMembro(membroAtual.getId()));
        reservasTable.setItems(ress);
    }

    private void renovarEmprestimo() {
        Emprestimo sel = emprestimosTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            resultadoLabel.setText("Selecione um empréstimo na tabela acima!");
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            return;
        }

        String resultado = controller.renovarEmprestimo(sel);
        resultadoLabel.setText(resultado);

        if (resultado.startsWith("SUCESSO")) {
            resultadoLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        } else {
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        }
        carregarDados();
    }

    private void devolverItem() {
        Emprestimo sel = emprestimosTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            resultadoLabel.setText("Selecione um empréstimo na tabela acima!");
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            return;
        }

        String resultado = controller.devolverItem(sel);
        resultadoLabel.setText(resultado);

        if (resultado.startsWith("SUCESSO")) {
            resultadoLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        } else {
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        }
        carregarDados();
    }

    private void cancelarReserva() {
        Reserva sel = reservasTable.getSelectionModel().getSelectedItem();
        if (sel == null) {
            resultadoLabel.setText("Selecione uma reserva na tabela acima!");
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            return;
        }

        String resultado = controller.cancelarReserva(sel);
        resultadoLabel.setText(resultado);

        if (resultado.startsWith("SUCESSO")) {
            resultadoLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
        } else {
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
        }
        carregarDados();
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
