package com.aula.view;

import com.aula.controller.BibliotecaController;
import com.aula.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class ConsultaItensController {
    @FXML private TableView<Item> itensTable;
    @FXML private TableColumn<Item, Integer> idColumn;
    @FXML private TableColumn<Item, String> tituloColumn;
    @FXML private TableColumn<Item, String> autorColumn;
    @FXML private TableColumn<Item, String> tipoColumn;
    @FXML private TableColumn<Item, Integer> anoColumn;
    @FXML private TableColumn<Item, Double> multaColumn;
    @FXML private Button adicionarButton;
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
        tituloColumn.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        autorColumn.setCellValueFactory(new PropertyValueFactory<>("autor"));
        tipoColumn.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        anoColumn.setCellValueFactory(new PropertyValueFactory<>("anoPublicacao"));
        multaColumn.setCellValueFactory(new PropertyValueFactory<>("multaDiaria"));

        if (adicionarButton != null) {
            adicionarButton.setOnAction(event -> abrirDialogAdicionar());
        }
        if (editarButton != null) {
            editarButton.setOnAction(event -> abrirDialogEditar());
        }
        if (excluirButton != null) {
            excluirButton.setOnAction(event -> excluirItem());
        }
        if (voltarButton != null) {
            voltarButton.setOnAction(event -> voltar());
        }
    }

    public void carregarItens() {
        ObservableList<Item> itens = FXCollections.observableArrayList(controller.listarItens());
        itensTable.setItems(itens);
    }

    private void abrirDialogAdicionar() {
        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle("Adicionar Item");
        dialog.setHeaderText("Preencha os dados do novo item");

        ButtonType btnSalvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvar, ButtonType.CANCEL);

        var grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField txtTitulo = new TextField();
        txtTitulo.setPromptText("Título do item");

        TextField txtAutor = new TextField();
        txtAutor.setPromptText("Nome do autor");

        TextField txtAno = new TextField();
        txtAno.setPromptText("Ano de publicação");

        TextField txtMulta = new TextField();
        txtMulta.setPromptText("Multa diária (R$)");

        TextField txtValidade = new TextField();
        txtValidade.setPromptText("Dias de validade da reserva");

        ComboBox<TipoItem> comboTipo = new ComboBox<>();
        comboTipo.getItems().addAll(TipoItem.values());
        comboTipo.setValue(TipoItem.LIVRO);

        grid.add(new Label("Título:"), 0, 0);
        grid.add(txtTitulo, 1, 0);
        grid.add(new Label("Autor:"), 0, 1);
        grid.add(txtAutor, 1, 1);
        grid.add(new Label("Tipo:"), 0, 2);
        grid.add(comboTipo, 1, 2);
        grid.add(new Label("Ano:"), 0, 3);
        grid.add(txtAno, 1, 3);
        grid.add(new Label("Multa/Dia:"), 0, 4);
        grid.add(txtMulta, 1, 4);
        grid.add(new Label("Validade Reserva:"), 0, 5);
        grid.add(txtValidade, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnSalvar) {
                String titulo = txtTitulo.getText().trim();
                String autor = txtAutor.getText().trim();
                String anoText = txtAno.getText().trim();
                String multaText = txtMulta.getText().trim();
                String validadeText = txtValidade.getText().trim();

                if (titulo.isEmpty() || autor.isEmpty() || anoText.isEmpty() || multaText.isEmpty() || validadeText.isEmpty()) {
                    return null;
                }

                try {
                    int ano = Integer.parseInt(anoText);
                    double multa = Double.parseDouble(multaText);
                    int validade = Integer.parseInt(validadeText);
                    int novoId = controller.listarItens().size() + 1;
                    TipoItem tipo = comboTipo.getValue();

                    return switch (tipo) {
                        case LIVRO -> new Livro(novoId, titulo, autor, ano, multa, validade);
                        case PERIODICO -> new Periodico(novoId, titulo, autor, ano, multa, validade);
                        case MIDIA -> new Midia(novoId, titulo, autor, ano, multa, validade);
                        case MONOGRAFIA -> new Monografia(novoId, titulo, autor, ano, multa, validade);
                    };
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(item -> {
            if (item != null) {
                controller.adicionarItem(item);
                carregarItens();
            }
        });
    }

    private void abrirDialogEditar() {
        Item selecionado = itensTable.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aviso");
            alert.setHeaderText(null);
            alert.setContentText("Selecione um item para editar!");
            alert.showAndWait();
            return;
        }

        Dialog<Item> dialog = new Dialog<>();
        dialog.setTitle("Editar Item");
        dialog.setHeaderText("Editando: " + selecionado.getTitulo());

        ButtonType btnSalvar = new ButtonType("Salvar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSalvar, ButtonType.CANCEL);

        var grid = new javafx.scene.layout.GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new javafx.geometry.Insets(20));

        TextField txtTitulo = new TextField(selecionado.getTitulo());
        TextField txtAutor = new TextField(selecionado.getAutor());
        TextField txtAno = new TextField(String.valueOf(selecionado.getAnoPublicacao()));
        TextField txtMulta = new TextField(String.valueOf(selecionado.getMultaDiaria()));
        TextField txtValidade = new TextField(String.valueOf(selecionado.getValidadeReserva()));

        ComboBox<TipoItem> comboTipo = new ComboBox<>();
        comboTipo.getItems().addAll(TipoItem.values());
        comboTipo.setValue(selecionado.getTipo());

        grid.add(new Label("Título:"), 0, 0);
        grid.add(txtTitulo, 1, 0);
        grid.add(new Label("Autor:"), 0, 1);
        grid.add(txtAutor, 1, 1);
        grid.add(new Label("Tipo:"), 0, 2);
        grid.add(comboTipo, 1, 2);
        grid.add(new Label("Ano:"), 0, 3);
        grid.add(txtAno, 1, 3);
        grid.add(new Label("Multa/Dia:"), 0, 4);
        grid.add(txtMulta, 1, 4);
        grid.add(new Label("Validade Reserva:"), 0, 5);
        grid.add(txtValidade, 1, 5);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnSalvar) {
                String titulo = txtTitulo.getText().trim();
                String autor = txtAutor.getText().trim();
                String anoText = txtAno.getText().trim();
                String multaText = txtMulta.getText().trim();
                String validadeText = txtValidade.getText().trim();

                if (titulo.isEmpty() || autor.isEmpty() || anoText.isEmpty() || multaText.isEmpty() || validadeText.isEmpty()) {
                    return null;
                }

                try {
                    int ano = Integer.parseInt(anoText);
                    double multa = Double.parseDouble(multaText);
                    int validade = Integer.parseInt(validadeText);
                    TipoItem tipo = comboTipo.getValue();

                    return switch (tipo) {
                        case LIVRO -> new Livro(selecionado.getId(), titulo, autor, ano, multa, validade);
                        case PERIODICO -> new Periodico(selecionado.getId(), titulo, autor, ano, multa, validade);
                        case MIDIA -> new Midia(selecionado.getId(), titulo, autor, ano, multa, validade);
                        case MONOGRAFIA -> new Monografia(selecionado.getId(), titulo, autor, ano, multa, validade);
                    };
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(item -> {
            if (item != null) {
                controller.removerItem(selecionado);
                controller.adicionarItem(item);
                carregarItens();
            }
        });
    }

    private void excluirItem() {
        Item selecionado = itensTable.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Aviso");
            alert.setHeaderText(null);
            alert.setContentText("Selecione um item para excluir!");
            alert.showAndWait();
            return;
        }

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Exclusão");
        confirmacao.setHeaderText(null);
        confirmacao.setContentText("Deseja excluir \"" + selecionado.getTitulo() + "\"?");

        confirmacao.showAndWait().ifPresent(resposta -> {
            if (resposta == ButtonType.OK) {
                controller.removerItem(selecionado);
                carregarItens();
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
