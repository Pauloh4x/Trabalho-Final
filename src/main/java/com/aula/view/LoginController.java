package com.aula.view;

import com.aula.controller.BibliotecaController;
import com.aula.model.Membro;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
    @FXML private TextField loginField;
    @FXML private PasswordField senhaField;
    @FXML private Button entrarButton;
    @FXML private Button cadastrarButton;

    private BibliotecaController controller;

    public void setController(BibliotecaController controller) {
        this.controller = controller;
    }

    @FXML
    public void initialize() {
        if (entrarButton != null) {
            entrarButton.setOnAction(event -> handleLogin());
        }
        if (cadastrarButton != null) {
            cadastrarButton.setOnAction(event -> navegarParaCadastro());
        }
    }

    private void handleLogin() {
        String login = loginField.getText().trim();
        String senha = senhaField.getText().trim();

        if (login.isEmpty() || senha.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Aviso", "Preencha todos os campos!");
            return;
        }

        Membro membro = controller.autenticar(login, senha);

        if (membro != null) {
            Stage stage = (Stage) loginField.getScene().getWindow();
            DashboardController dc = (DashboardController) NavigationHelper.navigateWithController(
                    stage, "/dashboard/dashboard.fxml", "Dashboard - Biblioteca");
            dc.setController(controller);
            dc.setMembro(membro);
        } else {
            showAlert(Alert.AlertType.ERROR, "Erro", "Login ou senha invalidos!");
        }
    }

    private void navegarParaCadastro() {
        Stage stage = (Stage) loginField.getScene().getWindow();
        CadastroMembroController cm = (CadastroMembroController) NavigationHelper.navigateWithController(
                stage, "/cadastro/cadastro.fxml", "Cadastro - Biblioteca");
        cm.setController(controller);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
