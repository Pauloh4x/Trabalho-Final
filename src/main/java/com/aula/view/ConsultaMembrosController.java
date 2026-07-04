package com.aula.view;

import com.aula.controller.BibliotecaController;
import com.aula.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class ConsultaMembrosController {
    @FXML private TableView<Membro> membrosTable;
    @FXML private TableColumn<Membro, Integer> idColumn;
    @FXML private TableColumn<Membro, String> nomeColumn;
    @FXML private TableColumn<Membro, String> loginColumn;
    @FXML private TableColumn<Membro, String> categoriaColumn;
    @FXML private TableColumn<Membro, Integer> limiteColumn;
    @FXML private TableColumn<Membro, Boolean> punidoColumn;
    @FXML private Button editarButton;
    @FXML private Button excluirButton;
    @FXML private Button voltarButton;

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
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nomeColumn.setCellValueFactory(new PropertyValueFactory<>("nome"));
        loginColumn.setCellValueFactory(new PropertyValueFactory<>("login"));
        categoriaColumn.setCellValueFactory(new PropertyValueFactory<>("categoria"));
        limiteColumn.setCellValueFactory(new PropertyValueFactory<>("limiteItens"));
        punidoColumn.setCellValueFactory(new PropertyValueFactory<>("punido"));

        if (editarButton != null) {
            editarButton.setOnAction(event -> abrirDialogEditar());
        }
        if (excluirButton != null) {
            excluirButton.setOnAction(event -> excluirMembro());
        }
        if (voltarButton != null) {
            voltarButton.setOnAction(event -> voltar());
        }
    }

    public void carregarMembros() {
        ObservableList<Membro> membros = FXCollections.observableArrayList(controller.listarMembros());
        membrosTable.setItems(membros);
    }

    private void abrirDialogEditar() {
        Membro selecionado = membrosTable.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aviso");
            alert.setHeaderText(null);
            alert.setContentText("Selecione um membro para editar!");
            alert.showAndWait();
            return;
        }

        Dialog<Membro> dialog = new Dialog<>();
        dialog.setTitle("Editar Membro");
        dialog.setHeaderText("Editando: " + selecionado.getNome());

        ButtonType btnSalvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvar, ButtonType.CANCEL);

        var grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField txtNome = new TextField(selecionado.getNome());
        TextField txtLogin = new TextField(selecionado.getLogin());
        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Nova senha (deixe vazio para manter)");

        ComboBox<CategoriaMembro> comboCategoria = new ComboBox<>();
        comboCategoria.getItems().addAll(CategoriaMembro.values());
        comboCategoria.setValue(selecionado.getCategoria());

        grid.add(new Label("Nome:"), 0, 0);
        grid.add(txtNome, 1, 0);
        grid.add(new Label("Login:"), 0, 1);
        grid.add(txtLogin, 1, 1);
        grid.add(new Label("Senha:"), 0, 2);
        grid.add(txtSenha, 1, 2);
        grid.add(new Label("Categoria:"), 0, 3);
        grid.add(comboCategoria, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnSalvar) {
                String nome = txtNome.getText().trim();
                String login = txtLogin.getText().trim();
                String senha = txtSenha.getText().trim();

                if (nome.isEmpty() || login.isEmpty()) {
                    return null;
                }

                if (!login.equals(selecionado.getLogin()) && controller.buscarMembroPorLogin(login) != null) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Erro");
                    alert.setHeaderText(null);
                    alert.setContentText("Login ja existe!");
                    alert.showAndWait();
                    return null;
                }

                String senhaFinal = senha.isEmpty() ? selecionado.getSenha() : senha;
                CategoriaMembro cat = comboCategoria.getValue();

                return switch (cat) {
                    case COMUM -> new MembroComum(selecionado.getId(), nome, login, senhaFinal);
                    case ESPECIAL -> new MembroEspecial(selecionado.getId(), nome, login, senhaFinal);
                };
            }
            return null;
        });

        dialog.showAndWait().ifPresent(membro -> {
            if (membro != null) {
                controller.atualizarMembro(membro);
                carregarMembros();
            }
        });
    }

    private void excluirMembro() {
        Membro selecionado = membrosTable.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aviso");
            alert.setHeaderText(null);
            alert.setContentText("Selecione um membro para excluir!");
            alert.showAndWait();
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Exclusão");
        confirmacao.setHeaderText(null);
        confirmacao.setContentText("Deseja excluir o membro \"" + selecionado.getNome() + "\"?");

        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.OK) {
                controller.removerMembro(selecionado);
                carregarMembros();
            }
        });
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
