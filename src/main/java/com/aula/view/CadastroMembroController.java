package com.aula.view;

import com.aula.controller.BibliotecaController;
import com.aula.model.Membro;
import com.aula.model.MembroComum;
import com.aula.model.MembroEspecial;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class CadastroMembroController {
    @FXML private TextField nomeField;
    @FXML private TextField loginField;
    @FXML private PasswordField senhaField;
    @FXML private RadioButton rbComum;
    @FXML private RadioButton rbEspecial;
    @FXML private Button cadastrarButton;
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
        if (cadastrarButton != null) {
            cadastrarButton.setOnAction(event -> cadastrarMembro());
        }
        if (voltarButton != null) {
            voltarButton.setOnAction(event -> voltar());
        }
    }

    private void cadastrarMembro() {
        String nome = nomeField.getText().trim();
        String login = loginField.getText().trim();
        String senha = senhaField.getText().trim();

        if (nome.isEmpty() || login.isEmpty() || senha.isEmpty()) {
            resultadoLabel.setText("Preencha todos os campos!");
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            return;
        }

        if (controller.buscarMembroPorLogin(login) != null) {
            resultadoLabel.setText("Login ja existe!");
            resultadoLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
            return;
        }

        boolean isEspecial = rbEspecial.isSelected();
        int novoId = controller.listarMembros().size() + 1;
        Membro novoMembro = isEspecial
                ? new MembroEspecial(novoId, nome, login, senha)
                : new MembroComum(novoId, nome, login, senha);

        controller.adicionarMembro(novoMembro);

        resultadoLabel.setText("Membro cadastrado com sucesso! ID: " + novoId);
        resultadoLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");

        nomeField.clear();
        loginField.clear();
        senhaField.clear();
    }

    @FXML
    private void voltar() {
        navegarParaDashboard();
    }

    private void navegarParaDashboard() {
        Stage stage = (Stage) voltarButton.getScene().getWindow();
        if (membroAtual == null) {
            LoginController lc = (LoginController) NavigationHelper.navigateWithController(
                    stage, "/login/login.fxml", "Login - Biblioteca");
            lc.setController(controller);
        } else {
            DashboardController dc = (DashboardController) NavigationHelper.navigateWithController(
                    stage, "/dashboard/dashboard.fxml", "Dashboard - Biblioteca");
            dc.setController(controller);
            dc.setMembro(membroAtual);
        }
    }
}
