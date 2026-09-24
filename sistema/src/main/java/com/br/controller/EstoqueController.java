package com.br.controller;

import com.br.model.Produto;
import com.br.service.ProdutoService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class EstoqueController {

    @FXML private TextField txtBusca;
    @FXML private TextField txtQuantidadeMovimentacao;
    @FXML private Label lblProdutoSelecionado;

    @FXML private TableView<Produto> tblEstoque;
    @FXML private TableColumn<Produto, Long> colId;
    @FXML private TableColumn<Produto, String> colCodigoBarras;
    @FXML private TableColumn<Produto, String> colDescricao;
    @FXML private TableColumn<Produto, BigDecimal> colEstoqueAtual;
    @FXML private TableColumn<Produto, String> colStatus;

    private final ProdutoService produtoService;
    private final ObservableList<Produto> listaProdutos = FXCollections.observableArrayList();
    private Produto produtoSelecionado;

    public EstoqueController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @FXML
    public void initialize() {
        configurarTabela();
        carregarProdutos();

        tblEstoque.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                produtoSelecionado = newSelection;
                lblProdutoSelecionado.setText(newSelection.getDescricao() + " (Atual: " + newSelection.getEstoqueAtual() + ")");
            }
        });
    }

    private void configurarTabela() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCodigoBarras.setCellValueFactory(new PropertyValueFactory<>("codigoBarras"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        colEstoqueAtual.setCellValueFactory(new PropertyValueFactory<>("estoqueAtual"));
        
        colStatus.setCellValueFactory(cellData -> {
            boolean ativo = cellData.getValue().getAtivo();
            return new SimpleStringProperty(ativo ? "Ativo" : "Inativo");
        });

        tblEstoque.setItems(listaProdutos);
    }

    private void carregarProdutos() {
        listaProdutos.setAll(produtoService.listarTodos());
    }

    @FXML
    public void onBuscar() {
        String termo = txtBusca.getText().trim().toLowerCase();
        if (termo.isEmpty()) {
            carregarProdutos();
            return;
        }

        List<Produto> filtrados = produtoService.listarTodos().stream()
                .filter(p -> p.getDescricao().toLowerCase().contains(termo) 
                        || (p.getCodigoBarras() != null && p.getCodigoBarras().toLowerCase().contains(termo)))
                .toList();

        listaProdutos.setAll(filtrados);
    }

    @FXML
    public void onReporEstoque() {
        if (!validarSelecaoEQuantidade()) return;

        try {
            BigDecimal qtd = new BigDecimal(txtQuantidadeMovimentacao.getText().replace(",", "."));
            produtoService.reporEstoque(produtoSelecionado.getId(), qtd);

            exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Estoque atualizado com sucesso!");
            limparFormulario();
            carregarProdutos();
        } catch (Exception e) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", e.getMessage());
        }
    }

    @FXML
    public void onDarBaixaEstoque() {
        if (!validarSelecaoEQuantidade()) return;

        try {
            BigDecimal qtd = new BigDecimal(txtQuantidadeMovimentacao.getText().replace(",", "."));
            produtoService.darBaixaEstoque(produtoSelecionado.getId(), qtd);

            exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Baixa de estoque realizada!");
            limparFormulario();
            carregarProdutos();
        } catch (Exception e) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", e.getMessage());
        }
    }

    private boolean validarSelecaoEQuantidade() {
        if (produtoSelecionado == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Atenção", "Selecione um produto na tabela.");
            return false;
        }

        String qtdText = txtQuantidadeMovimentacao.getText().trim();
        if (qtdText.isEmpty()) {
            exibirAlerta(Alert.AlertType.WARNING, "Atenção", "Informe a quantidade para movimentação.");
            return false;
        }

        try {
            BigDecimal qtd = new BigDecimal(qtdText.replace(",", "."));
            if (qtd.compareTo(BigDecimal.ZERO) <= 0) {
                exibirAlerta(Alert.AlertType.WARNING, "Atenção", "A quantidade deve ser maior que zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Digite um valor numérico válido.");
            return false;
        }

        return true;
    }

    private void limparFormulario() {
        produtoSelecionado = null;
        lblProdutoSelecionado.setText("Nenhum");
        txtQuantidadeMovimentacao.clear();
        tblEstoque.getSelectionModel().clearSelection();
    }

    private void exibirAlerta(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}