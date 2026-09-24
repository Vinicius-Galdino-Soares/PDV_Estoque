package com.br.controller;

import com.br.model.Produto;
import com.br.model.Produto.TipoItem;
import com.br.service.ProdutoService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ItemServicoController {

    @FXML private ComboBox<TipoItem> cbTipoItem;
    @FXML private TextField txtCodigoBarras;
    @FXML private Label lblCodigoBarras;
    @FXML private TextField txtDescricao;
    @FXML private TextField txtPrecoCusto; // Novo campo
    @FXML private TextField txtPrecoVenda;
    @FXML private TextField txtEstoqueAtual;
    @FXML private Label lblEstoqueAtual;

    @FXML private TableView<Produto> tblProdutos;
    @FXML private TableColumn<Produto, Long> colId;
    @FXML private TableColumn<Produto, TipoItem> colTipo;
    @FXML private TableColumn<Produto, String> colCodigoBarras;
    @FXML private TableColumn<Produto, String> colDescricao;
    @FXML private TableColumn<Produto, BigDecimal> colPrecoCusto; // Nova coluna
    @FXML private TableColumn<Produto, BigDecimal> colPrecoVenda;
    @FXML private TableColumn<Produto, BigDecimal> colEstoque;
    @FXML private TableColumn<Produto, Boolean> colAtivo;

    private final ProdutoService produtoService;
    private final ObservableList<Produto> listaProdutos = FXCollections.observableArrayList();
    private Produto produtoSelecionado;

    public ItemServicoController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @FXML
    public void initialize() {
        cbTipoItem.setItems(FXCollections.observableArrayList(TipoItem.values()));
        cbTipoItem.getSelectionModel().select(TipoItem.PRODUTO);

        // Oculta/Desabilita os campos quando for SERVICO
        cbTipoItem.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean isProduto = (newVal == TipoItem.PRODUTO);
            txtCodigoBarras.setDisable(!isProduto);
            txtEstoqueAtual.setDisable(!isProduto);
            
            if (!isProduto) {
                txtCodigoBarras.clear();
                txtEstoqueAtual.clear();
            }
        });

        configurarTabela();
        carregarProdutos();

        tblProdutos.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                produtoSelecionado = newSel;
                preencherFormulario(newSel);
            }
        });
    }

    private void configurarTabela() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipoItem"));
        colCodigoBarras.setCellValueFactory(new PropertyValueFactory<>("codigoBarras"));
        colDescricao.setCellValueFactory(new PropertyValueFactory<>("descricao"));
        
        if (colPrecoCusto != null) {
            colPrecoCusto.setCellValueFactory(new PropertyValueFactory<>("precoCusto"));
        }
        
        colPrecoVenda.setCellValueFactory(new PropertyValueFactory<>("precoVenda"));
        colEstoque.setCellValueFactory(new PropertyValueFactory<>("estoqueAtual"));
        colAtivo.setCellValueFactory(new PropertyValueFactory<>("ativo"));

        tblProdutos.setItems(listaProdutos);
    }

    private void carregarProdutos() {
        listaProdutos.setAll(produtoService.listarTodos());
    }

    @FXML
    public void onSalvar() {
        try {
            Produto item = (produtoSelecionado != null) ? produtoSelecionado : new Produto();

            TipoItem tipo = cbTipoItem.getValue();
            item.setTipoItem(tipo);
            item.setDescricao(txtDescricao.getText().trim());
            item.setPrecoVenda(new BigDecimal(txtPrecoVenda.getText().replace(",", ".")));

            // Leitura e gravação do Preço de Custo
            if (txtPrecoCusto != null && !txtPrecoCusto.getText().isBlank()) {
                item.setPrecoCusto(new BigDecimal(txtPrecoCusto.getText().replace(",", ".")));
            } else {
                item.setPrecoCusto(BigDecimal.ZERO);
            }

            if (tipo == TipoItem.PRODUTO) {
                item.setCodigoBarras(txtCodigoBarras.getText().trim());
                if (!txtEstoqueAtual.getText().isBlank()) {
                    item.setEstoqueAtual(new BigDecimal(txtEstoqueAtual.getText().replace(",", ".")));
                }
            } else {
                item.setCodigoBarras(null);
                item.setEstoqueAtual(BigDecimal.ZERO);
            }

            produtoService.salvar(item);
            exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Item salvo com sucesso!");

            onLimpar();
            carregarProdutos();
        } catch (NumberFormatException e) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Insira valores numéricos válidos para os preços.");
        } catch (Exception e) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", e.getMessage());
        }
    }

    @FXML
    public void onAlternarStatus() {
        if (produtoSelecionado == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Atenção", "Selecione um item na tabela.");
            return;
        }

        produtoService.alternarStatusAtivo(produtoSelecionado.getId());
        carregarProdutos();
        onLimpar();
    }

    @FXML
    public void onLimpar() {
        produtoSelecionado = null;
        cbTipoItem.getSelectionModel().select(TipoItem.PRODUTO);
        txtCodigoBarras.clear();
        txtDescricao.clear();
        if (txtPrecoCusto != null) txtPrecoCusto.clear();
        txtPrecoVenda.clear();
        txtEstoqueAtual.clear();
        tblProdutos.getSelectionModel().clearSelection();
    }

    private void preencherFormulario(Produto p) {
        cbTipoItem.getSelectionModel().select(p.getTipoItem() != null ? p.getTipoItem() : TipoItem.PRODUTO);
        txtCodigoBarras.setText(p.getCodigoBarras() != null ? p.getCodigoBarras() : "");
        txtDescricao.setText(p.getDescricao());
        
        if (txtPrecoCusto != null) {
            txtPrecoCusto.setText(p.getPrecoCusto() != null ? p.getPrecoCusto().toString() : "0.00");
        }
        
        txtPrecoVenda.setText(p.getPrecoVenda() != null ? p.getPrecoVenda().toString() : "0.00");
        txtEstoqueAtual.setText(p.getEstoqueAtual() != null ? p.getEstoqueAtual().toString() : "0");
    }

    private void exibirAlerta(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}