package com.aula.view;

import com.aula.controller.BibliotecaController;
import com.aula.model.Membro;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DashboardController {
    @FXML private Label bemVindoLabel;
    @FXML private Label categoriaLabel;
    @FXML private Label limiteLabel;
    @FXML private Button emprestimoButton;
    @FXML private Button reservaButton;
    @FXML private Button devolucaoButton;
    @FXML private Button itensButton;
    @FXML private Button cadastroButton;
    @FXML private Button membrosButton;
    @FXML private Button logoutButton;

    private BibliotecaController controller;
    private Membro membroAtual;

    public void setController(BibliotecaController controller) {
        this.controller = controller;
    }

    public void setMembro(Membro membro) {
        this.membroAtual = membro;
        if (membro != null && bemVindoLabel != null) {
            bemVindoLabel.setText("Bem-vindo, " + membro.getNome() + "!");
            categoriaLabel.setText("Categoria: " + membro.getCategoria());
            limiteLabel.setText("Limite de itens: " + membro.getLimiteItens());
        }
    }

    @FXML
    public void initialize() {
        if (emprestimoButton != null) emprestimoButton.setOnAction(event -> navegarPara("emprestimo"));
        if (reservaButton != null) reservaButton.setOnAction(event -> navegarPara("reserva"));
        if (devolucaoButton != null) devolucaoButton.setOnAction(event -> navegarPara("devolucao"));
        if (itensButton != null) itensButton.setOnAction(event -> navegarPara("itens"));
        if (cadastroButton != null) cadastroButton.setOnAction(event -> navegarPara("cadastro"));
        if (membrosButton != null) membrosButton.setOnAction(event -> navegarPara("membros"));
        if (logoutButton != null) logoutButton.setOnAction(event -> logout());
    }

    private void navegarPara(String tela) {
        Stage stage = (Stage) emprestimoButton.getScene().getWindow();
        String fxmlPath = switch (tela) {
            case "emprestimo" -> "/emprestimo/emprestimo.fxml";
            case "reserva" -> "/reserva/reserva.fxml";
            case "devolucao" -> "/meuslivros/meuslivros.fxml";
            case "itens" -> "/itens/itens.fxml";
            case "cadastro" -> "/cadastro/cadastro.fxml";
            case "membros" -> "/membros/membros.fxml";
            default -> null;
        };
        String titulo = switch (tela) {
            case "emprestimo" -> "Empréstimo de Itens";
            case "reserva" -> "Reservar Item";
            case "devolucao" -> "Meus Livros";
            case "itens" -> "Catálogo de Itens";
            case "cadastro" -> "Cadastrar Membro";
            case "membros" -> "Membros Cadastrados";
            default -> "";
        };

        Object ctrl = NavigationHelper.navigateWithController(stage, fxmlPath, titulo);

        if (ctrl instanceof EmprestimoController ec) {
            ec.setController(controller);
            ec.setMembro(membroAtual);
            ec.carregarItens();
        } else if (ctrl instanceof ReservaController rc) {
            rc.setController(controller);
            rc.setMembro(membroAtual);
            rc.carregarItens();
        } else if (ctrl instanceof MeusLivrosController ml) {
            ml.setController(controller);
            ml.setMembro(membroAtual);
            ml.carregarDados();
        } else if (ctrl instanceof ConsultaItensController ci) {
            ci.setController(controller);
            ci.setMembro(membroAtual);
            ci.carregarItens();
        } else if (ctrl instanceof CadastroMembroController cm) {
            cm.setController(controller);
            cm.setMembro(membroAtual);
        } else if (ctrl instanceof ConsultaMembrosController cme) {
            cme.setController(controller);
            cme.setMembro(membroAtual);
            cme.carregarMembros();
        }
    }

    private void logout() {
        Stage stage = (Stage) logoutButton.getScene().getWindow();
        LoginController lc = (LoginController) NavigationHelper.navigateWithController(
                stage, "/login/login.fxml", "Login - Biblioteca");
        lc.setController(controller);
    }
}
