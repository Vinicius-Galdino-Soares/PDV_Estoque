package com.br.controller;

import com.br.model.KitPromocional;
import com.br.model.Produto;
import com.br.model.Promocao;
import com.br.service.KitPromocaoService;
import com.br.service.ProdutoService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.StringConverter;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Component
public class PromocaoController {

    // Inputs do Kit/Promoção
    @FXML private TextField txtNome;
    @FXML private TextField txtCodigoEan;
    @FXML private TextField txtPrecoPromocional;

    // Inputs para adicionar itens ao Kit
    @FXML private ComboBox<Produto> cbProduto;
    @FXML private TextField txtQtdItem;

    // Tabela Temporária dos Itens do Kit
    @FXML private TableView<KitPromocional> tblItensKit;
    @FXML private TableColumn<KitPromocional, String> colKitTipo;
    @FXML private TableColumn<KitPromocional, String> colKitCodigo;
    @FXML private TableColumn<KitPromocional, String> colKitDescricao;
    @FXML private TableColumn<KitPromocional, BigDecimal> colKitQtd;

    // Tabela Principal de Kits/Promoções Cadastradas
    @FXML private TableView<Promocao> tblPromocoes;
    @FXML private TableColumn<Promocao, Long> colId;
    @FXML private TableColumn<Promocao, String> colNome;
    @FXML private TableColumn<Promocao, String> colCodigoEan;
    @FXML private TableColumn<Promocao, String> colItensResumo;
    @FXML private TableColumn<Promocao, BigDecimal> colPrecoPromocional;
    @FXML private TableColumn<Promocao, Boolean> colAtivo;

    private final KitPromocaoService kitPromocaoService;
    private final ProdutoService produtoService;

    private final ObservableList<KitPromocional> listaItensKitTemp = FXCollections.observableArrayList();
    private final ObservableList<Promocao> listaPromocoes = FXCollections.observableArrayList();
    private Promocao promocaoSelecionada;

    public PromocaoController(KitPromocaoService kitPromocaoService, ProdutoService produtoService) {
        this.kitPromocaoService = kitPromocaoService;
        this.produtoService = produtoService;
    }

    @FXML
    public void initialize() {
        carregarProdutosCombo();
        configurarTabelas();
        carregarPromocoes();

        tblPromocoes.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                promocaoSelecionada = newSel;
                preencherFormulario(newSel);
            }
        });
    }

    private void carregarProdutosCombo() {
        cbProduto.setItems(FXCollections.observableArrayList(produtoService.listarTodos()));

        cbProduto.setConverter(new StringConverter<>() {
            @Override
            public String toString(Produto produto) {
                if (produto == null) return "";
                String tipo = produto.getTipoItem() != null ? "[" + produto.getTipoItem() + "] " : "";
                String ean = (produto.getCodigoBarras() != null && !produto.getCodigoBarras().isBlank()) 
                        ? produto.getCodigoBarras() + " - " : "";
                return tipo + ean + produto.getDescricao();
            }

            @Override
            public Produto fromString(String string) {
                return null;
            }
        });
    }

    private void configurarTabelas() {
        // Tabela Temporária (Composição do Kit)
        if (colKitTipo != null) {
            colKitTipo.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getProduto().getTipoItem() != null 
                    ? cellData.getValue().getProduto().getTipoItem().toString() : "PRODUTO"));
        }
        if (colKitCodigo != null) {
            colKitCodigo.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getProduto().getCodigoBarras() != null 
                    ? cellData.getValue().getProduto().getCodigoBarras() : "-"));
        }
        if (colKitDescricao != null) {
            colKitDescricao.setCellValueFactory(cellData -> 
                new SimpleStringProperty(cellData.getValue().getProduto().getDescricao()));
        }
        if (colKitQtd != null) {
            colKitQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        }
        if (tblItensKit != null) {
            tblItensKit.setItems(listaItensKitTemp);
        }

        // Tabela Principal (Promoções Cadastradas)
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCodigoEan.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getCodigoEan() != null ? cellData.getValue().getCodigoEan() : "-"));
        
        colItensResumo.setCellValueFactory(cellData -> {
            if (cellData.getValue().getItens() == null || cellData.getValue().getItens().isEmpty()) {
                return new SimpleStringProperty("Sem itens");
            }
            String resumo = cellData.getValue().getItens().stream()
                    .map(i -> i.getQuantidade().stripTrailingZeros().toPlainString() + "x " + i.getProduto().getDescricao())
                    .collect(Collectors.joining(", "));
            return new SimpleStringProperty(resumo);
        });

        colPrecoPromocional.setCellValueFactory(new PropertyValueFactory<>("precoPromocional"));
        colAtivo.setCellValueFactory(new PropertyValueFactory<>("ativo"));

        tblPromocoes.setItems(listaPromocoes);
    }

    private void carregarPromocoes() {
        listaPromocoes.setAll(kitPromocaoService.listarTodas());
    }

    @FXML
    public void onAdicionarItemKit() {
        Produto produto = cbProduto.getValue();
        if (produto == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Atenção", "Selecione um produto ou serviço.");
            return;
        }

        BigDecimal qtd;
        try {
            String qtdTexto = (txtQtdItem != null && !txtQtdItem.getText().isBlank()) ? txtQtdItem.getText().replace(",", ".") : "1";
            qtd = new BigDecimal(qtdTexto);
            if (qtd.compareTo(BigDecimal.ZERO) <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Informe uma quantidade válida e maior que zero.");
            return;
        }

        KitPromocional item = new KitPromocional();
        item.setProduto(produto);
        item.setQuantidade(qtd);

        listaItensKitTemp.add(item);

        cbProduto.getSelectionModel().clearSelection();
        if (txtQtdItem != null) txtQtdItem.setText("1");
    }

    @FXML
    public void onRemoverItemKit() {
        if (tblItensKit == null) return;
        KitPromocional selecionado = tblItensKit.getSelectionModel().getSelectedItem();
        if (selecionado != null) {
            listaItensKitTemp.remove(selecionado);
        } else {
            exibirAlerta(Alert.AlertType.WARNING, "Atenção", "Selecione um item da lista do kit para remover.");
        }
    }

    @FXML
    public void onSalvar() {
        try {
            String nome = txtNome.getText().trim();
            if (nome.isEmpty()) {
                exibirAlerta(Alert.AlertType.WARNING, "Atenção", "Informe o nome da promoção ou kit.");
                return;
            }

            Promocao p = (promocaoSelecionada != null) ? promocaoSelecionada : new Promocao();
            p.setNome(nome);
            
            String ean = txtCodigoEan.getText().trim();
            p.setCodigoEan(ean.isEmpty() ? null : ean);
            p.setPrecoPromocional(new BigDecimal(txtPrecoPromocional.getText().replace(",", ".")));

            // Sincroniza a lista de itens do kit
            p.getItens().clear();
            for (KitPromocional itemTemp : listaItensKitTemp) {
                itemTemp.setPromocao(p);
                p.getItens().add(itemTemp);
            }

            kitPromocaoService.salvar(p);
            exibirAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Promoção/Kit salva com sucesso!");

            onLimpar();
            carregarPromocoes();
        } catch (NumberFormatException e) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", "Verifique o valor do preço promocional.");
        } catch (Exception e) {
            exibirAlerta(Alert.AlertType.ERROR, "Erro", e.getMessage());
        }
    }

    @FXML
    public void onAlternarStatus() {
        if (promocaoSelecionada == null) {
            exibirAlerta(Alert.AlertType.WARNING, "Atenção", "Selecione uma promoção na tabela.");
            return;
        }

        kitPromocaoService.alternarStatus(promocaoSelecionada.getId());
        carregarPromocoes();
        onLimpar();
    }

    @FXML
    public void onLimpar() {
        promocaoSelecionada = null;
        txtNome.clear();
        txtCodigoEan.clear();
        txtPrecoPromocional.clear();
        if (cbProduto != null) cbProduto.getSelectionModel().clearSelection();
        if (txtQtdItem != null) txtQtdItem.setText("1");
        listaItensKitTemp.clear();
        tblPromocoes.getSelectionModel().clearSelection();
    }

    private void preencherFormulario(Promocao p) {
        txtNome.setText(p.getNome());
        txtCodigoEan.setText(p.getCodigoEan() != null ? p.getCodigoEan() : "");
        txtPrecoPromocional.setText(p.getPrecoPromocional() != null ? p.getPrecoPromocional().toString() : "");

        if (p.getItens() != null) {
            listaItensKitTemp.setAll(p.getItens());
        } else {
            listaItensKitTemp.clear();
        }
    }

    private void exibirAlerta(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}