package com.br.controller;

import com.br.model.*;
import com.br.service.KitPromocaoService;
import com.br.service.ProdutoService;
import com.br.service.UsuarioService;
import com.br.service.VendaService;
import com.br.util.SessaoUsuario;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.KeyCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Component
public class PdvController {

    // Inputs Superiores
    @FXML private TextField txtBuscaProduto;
    @FXML private TextField txtQuantidadeInput;
    @FXML private Button btnAdicionar;

    // Tabela Central
    @FXML private TableView<ItemVenda> tblItensVenda;
    @FXML private TableColumn<ItemVenda, Integer> colItem;
    @FXML private TableColumn<ItemVenda, String> colCodigo;
    @FXML private TableColumn<ItemVenda, String> colDescricao;
    @FXML private TableColumn<ItemVenda, BigDecimal> colQtd;
    @FXML private TableColumn<ItemVenda, BigDecimal> colPrecoUnit;
    @FXML private TableColumn<ItemVenda, BigDecimal> colDesconto;
    @FXML private TableColumn<ItemVenda, BigDecimal> colTotalItem;

    // Painel Lateral - Detalhes
    @FXML private Label lblDetalheCodigo;
    @FXML private Label lblDetalheNome;
    @FXML private Label lblDetalhePrecoUnit;
    @FXML private Label lblDetalheQtd;
    @FXML private Label lblDetalheDesconto;
    @FXML private Label lblDetalheTotalItem;

    // Painel Lateral - Totais
    @FXML private Label lblSubtotalCompra;
    @FXML private Label lblTotalDescontoCompra;
    @FXML private Label lblTotalPagar;

    private final ProdutoService produtoService;
    private final VendaService vendaService;
    private final UsuarioService usuarioService;
    private final KitPromocaoService kitPromocaoService;

    private final ObservableList<ItemVenda> listaItens = FXCollections.observableArrayList();
    private final ContextMenu popupSugestoes = new ContextMenu();

    public PdvController(ProdutoService produtoService, 
                         VendaService vendaService, 
                         UsuarioService usuarioService,
                         KitPromocaoService kitPromocaoService) {
        this.produtoService = produtoService;
        this.vendaService = vendaService;
        this.usuarioService = usuarioService;
        this.kitPromocaoService = kitPromocaoService;
    }

    @FXML
    public void initialize() {
        configurarTabela();
        configurarAutocompleteEAtalhos();

        txtQuantidadeInput.setText("1");

        tblItensVenda.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            preencherDetalhesItem(newSel);
        });
    }

    private void configurarTabela() {
        colItem.setCellValueFactory(cellData -> 
            new SimpleObjectProperty<>(tblItensVenda.getItems().indexOf(cellData.getValue()) + 1));
        colCodigo.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getProduto().getCodigoBarras() != null 
                ? cellData.getValue().getProduto().getCodigoBarras() : "-"));
        colDescricao.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getProduto().getDescricao()));
        
        colQtd.setCellValueFactory(new PropertyValueFactory<>("quantidade"));
        colPrecoUnit.setCellValueFactory(new PropertyValueFactory<>("precoUnitario"));
        
        colDesconto.setCellValueFactory(cellData -> {
            BigDecimal precoNormal = cellData.getValue().getProduto().getPrecoVenda();
            BigDecimal precoAplicado = cellData.getValue().getPrecoUnitario();
            BigDecimal descontoUnit = precoNormal.subtract(precoAplicado);
            if (descontoUnit.compareTo(BigDecimal.ZERO) < 0) descontoUnit = BigDecimal.ZERO;
            return new SimpleObjectProperty<>(descontoUnit.multiply(cellData.getValue().getQuantidade()));
        });

        colTotalItem.setCellValueFactory(new PropertyValueFactory<>("subtotal"));

        tblItensVenda.setItems(listaItens);
    }

    private void configurarAutocompleteEAtalhos() {
        txtBuscaProduto.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                popupSugestoes.hide();
                onAdicionarProduto();
            }
        });

        txtQuantidadeInput.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                onAdicionarProduto();
            }
        });

        txtBuscaProduto.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || newValue.trim().length() < 2) {
                popupSugestoes.hide();
                return;
            }

            String termo = newValue.trim().toLowerCase();
            List<Produto> filtrados = produtoService.listarTodos().stream()
                    .filter(p -> p.getAtivo() && (
                            p.getDescricao().toLowerCase().contains(termo) ||
                            (p.getCodigoBarras() != null && p.getCodigoBarras().contains(termo))
                    ))
                    .limit(8)
                    .toList();

            if (filtrados.isEmpty()) {
                popupSugestoes.hide();
            } else {
                popupSugestoes.getItems().clear();
                for (Produto p : filtrados) {
                    MenuItem item = new MenuItem((p.getCodigoBarras() != null ? p.getCodigoBarras() + " - " : "") 
                            + p.getDescricao() + " (R$ " + p.getPrecoVenda() + ")");
                    item.setOnAction(e -> {
                        txtBuscaProduto.setText(p.getCodigoBarras() != null ? p.getCodigoBarras() : p.getDescricao());
                        popupSugestoes.hide();
                        onAdicionarProduto();
                    });
                    popupSugestoes.getItems().add(item);
                }

                if (!popupSugestoes.isShowing()) {
                    popupSugestoes.show(txtBuscaProduto, Side.BOTTOM, 0, 0);
                }
            }
        });
    }

    @FXML
    public void onAdicionarProduto() {
        String termo = txtBuscaProduto.getText().trim();
        if (termo.isEmpty()) return;

        BigDecimal qtd;
        try {
            qtd = new BigDecimal(txtQuantidadeInput.getText().replace(",", "."));
            if (qtd.compareTo(BigDecimal.ZERO) <= 0) qtd = BigDecimal.ONE;
        } catch (NumberFormatException e) {
            qtd = BigDecimal.ONE;
        }

        // 1. Tenta buscar primeiro se o código informado é o EAN de um KIT/PROMOÇÃO
        Optional<Promocao> kitOpt = kitPromocaoService.buscarPorCodigoEan(termo);
        if (kitOpt.isPresent()) {
            adicionarKitDireto(kitOpt.get(), qtd);
            finalizarAdicao();
            return;
        }

        // 2. Se não for Kit pelo EAN, busca como Produto normal
        Optional<Produto> produtoOpt = produtoService.buscarPorCodigoBarras(termo);
        if (produtoOpt.isEmpty()) {
            produtoOpt = produtoService.listarTodos().stream()
                    .filter(p -> p.getAtivo() && p.getDescricao().equalsIgnoreCase(termo))
                    .findFirst();
        }

        if (produtoOpt.isPresent()) {
            Produto produto = produtoOpt.get();

            ItemVenda item = new ItemVenda();
            item.setProduto(produto);
            item.setQuantidade(qtd);
            item.setPrecoUnitario(produto.getPrecoVenda());
            item.setSubtotal(produto.getPrecoVenda().multiply(qtd));

            listaItens.add(item);
            tblItensVenda.getSelectionModel().select(item);
            
            finalizarAdicao();
        } else {
            exibirAlerta("Item não encontrado", "Nenhum produto ou kit promocional encontrado para o termo informado.");
        }
    }

    private void adicionarKitDireto(Promocao kit, BigDecimal quantidadeKits) {
        if (kit.getItens() == null || kit.getItens().isEmpty()) return;

        // Soma total sem desconto dos itens do Kit
        BigDecimal precoNormalTotal = kit.getItens().stream()
                .map(i -> i.getProduto().getPrecoVenda().multiply(i.getQuantidade()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Fator de desconto proporcional para distribuir entre os itens do Kit
        BigDecimal fatorDesconto = (precoNormalTotal.compareTo(BigDecimal.ZERO) > 0)
                ? kit.getPrecoPromocional().divide(precoNormalTotal, 4, RoundingMode.HALF_UP)
                : BigDecimal.ONE;

        for (KitPromocional kp : kit.getItens()) {
            BigDecimal qtdTotalItem = kp.getQuantidade().multiply(quantidadeKits);
            BigDecimal precoUnitarioDesconto = kp.getProduto().getPrecoVenda().multiply(fatorDesconto).setScale(2, RoundingMode.HALF_UP);

            ItemVenda item = new ItemVenda();
            item.setProduto(kp.getProduto());
            item.setQuantidade(qtdTotalItem);
            item.setPrecoUnitario(precoUnitarioDesconto);
            item.setSubtotal(precoUnitarioDesconto.multiply(qtdTotalItem));

            listaItens.add(item);
        }
    }

    private void finalizarAdicao() {
        recalcularPromocoesEKits();
        atualizarTotais();
        txtBuscaProduto.clear();
        txtQuantidadeInput.setText("1");
        txtBuscaProduto.requestFocus();
    }

    private void recalcularPromocoesEKits() {
        List<Promocao> kitsAtivos = kitPromocaoService.listarAtivas();
        if (kitsAtivos.isEmpty() || listaItens.isEmpty()) return;

        for (Promocao kit : kitsAtivos) {
            if (kit.getItens() == null || kit.getItens().isEmpty()) continue;

            // Verifica se todos os produtos do Kit estão no carrinho nas quantidades necessárias
            boolean kitCompletoNoCarrinho = true;
            for (KitPromocional kp : kit.getItens()) {
                BigDecimal qtdNoCarrinho = listaItens.stream()
                        .filter(i -> i.getProduto().getId().equals(kp.getProduto().getId()))
                        .map(ItemVenda::getQuantidade)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                if (qtdNoCarrinho.compareTo(kp.getQuantidade()) < 0) {
                    kitCompletoNoCarrinho = false;
                    break;
                }
            }

            // Se o combo está presente no carrinho, ajusta os preços unitários para refletir o desconto do Kit
            if (kitCompletoNoCarrinho) {
                BigDecimal precoNormalTotal = kit.getItens().stream()
                        .map(i -> i.getProduto().getPrecoVenda().multiply(i.getQuantidade()))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal fatorDesconto = (precoNormalTotal.compareTo(BigDecimal.ZERO) > 0)
                        ? kit.getPrecoPromocional().divide(precoNormalTotal, 4, RoundingMode.HALF_UP)
                        : BigDecimal.ONE;

                for (KitPromocional kp : kit.getItens()) {
                    for (ItemVenda itemCarrinho : listaItens) {
                        if (itemCarrinho.getProduto().getId().equals(kp.getProduto().getId())) {
                            BigDecimal precoComDesconto = kp.getProduto().getPrecoVenda().multiply(fatorDesconto).setScale(2, RoundingMode.HALF_UP);
                            itemCarrinho.setPrecoUnitario(precoComDesconto);
                            itemCarrinho.setSubtotal(precoComDesconto.multiply(itemCarrinho.getQuantidade()));
                        }
                    }
                }
            }
        }
        tblItensVenda.refresh();
    }

    @FXML
    public void onFinalizarVenda() {
        if (listaItens.isEmpty()) {
            exibirAlerta("Atenção", "Adicione pelo menos um item para finalizar a venda.");
            return;
        }

        Usuario operador = SessaoUsuario.getInstance().getUsuarioLogado();
        if (operador == null) {
            operador = usuarioService.buscarPorLogin("admin")
                    .orElseGet(() -> usuarioService.listarTodos().stream().findFirst().orElse(null));
        }

        if (operador == null) {
            exibirAlerta("Erro de Autenticação", "Não há nenhum operador/usuário cadastrado no sistema para vincular à venda.");
            return;
        }

        try {
            Venda vendaRealizada = vendaService.finalizarVenda(operador, listaItens);

            exibirAlerta("Sucesso", "Venda #" + vendaRealizada.getId() + " realizada com sucesso!");
            listaItens.clear();
            limparDetalhes();
            atualizarTotais();
            txtBuscaProduto.requestFocus();
        } catch (Exception e) {
            exibirAlerta("Erro ao finalizar", e.getMessage());
        }
    }

    private void atualizarTotais() {
        BigDecimal totalPagar = listaItens.stream()
                .map(ItemVenda::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal subtotalOriginal = listaItens.stream()
                .map(i -> i.getProduto().getPrecoVenda().multiply(i.getQuantidade()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalDesconto = subtotalOriginal.subtract(totalPagar);
        if (totalDesconto.compareTo(BigDecimal.ZERO) < 0) totalDesconto = BigDecimal.ZERO;

        lblSubtotalCompra.setText(String.format("R$ %.2f", subtotalOriginal));
        lblTotalDescontoCompra.setText(String.format("R$ %.2f", totalDesconto));
        lblTotalPagar.setText(String.format("R$ %.2f", totalPagar));
    }

    private void preencherDetalhesItem(ItemVenda item) {
        if (item != null) {
            BigDecimal precoNormal = item.getProduto().getPrecoVenda();
            BigDecimal precoAplicado = item.getPrecoUnitario();
            BigDecimal descontoUnit = precoNormal.subtract(precoAplicado);
            if (descontoUnit.compareTo(BigDecimal.ZERO) < 0) descontoUnit = BigDecimal.ZERO;
            BigDecimal descontoTotalItem = descontoUnit.multiply(item.getQuantidade());

            lblDetalheCodigo.setText(item.getProduto().getCodigoBarras() != null ? item.getProduto().getCodigoBarras() : "-");
            lblDetalheNome.setText(item.getProduto().getDescricao());
            lblDetalhePrecoUnit.setText(String.format("R$ %.2f", item.getPrecoUnitario()));
            lblDetalheQtd.setText(item.getQuantidade().toString());
            lblDetalheDesconto.setText(String.format("R$ %.2f", descontoTotalItem));
            lblDetalheTotalItem.setText(String.format("R$ %.2f", item.getSubtotal()));
        } else {
            limparDetalhes();
        }
    }

    private void limparDetalhes() {
        lblDetalheCodigo.setText("-");
        lblDetalheNome.setText("-");
        lblDetalhePrecoUnit.setText("R$ 0,00");
        lblDetalheQtd.setText("0");
        lblDetalheDesconto.setText("R$ 0,00");
        lblDetalheTotalItem.setText("R$ 0,00");
    }

    private void exibirAlerta(String titulo, String mensagem) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}