package com.br.controller;

import com.br.model.ItemVenda;
import com.br.model.Produto;
import com.br.model.Produto.TipoItem;
import com.br.model.Venda;
import com.br.service.ProdutoService;
import com.br.service.VendaService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.util.StringConverter;
import org.springframework.stereotype.Controller;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
public class RelatorioVendasController {

    // Componentes de Filtro
    @FXML private DatePicker dpDataInicio;
    @FXML private DatePicker dpDataFim;
    @FXML private ComboBox<String> cbTipoItem;
    @FXML private ComboBox<Produto> cbItemEspecifico;

    // Indicadores / Rótulos
    @FXML private Label lblReceitaTotal;
    @FXML private Label lblDespesasTotal;
    @FXML private Label lblSaldoNeto;

    // Gráficos
    @FXML private BarChart<String, Number> barChartVendas;
    @FXML private PieChart pieChartMaisVendidos;

    private final VendaService vendaService;
    private final ProdutoService produtoService;

    private final DateTimeFormatter fmtExibicaoDia = DateTimeFormatter.ofPattern("dd/MM");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    public RelatorioVendasController(VendaService vendaService, ProdutoService produtoService) {
        this.vendaService = vendaService;
        this.produtoService = produtoService;
    }

    @FXML
    public void initialize() {
        configurarFiltros();
        processarCalculosGraficos();
    }

    private void configurarFiltros() {
        // Popula Opções do ComboBox de Filtro ("TODOS", "PRODUTO", "SERVICO")
        cbTipoItem.setItems(FXCollections.observableArrayList("TODOS", "PRODUTO", "SERVICO"));
        cbTipoItem.setValue("TODOS");

        // Formatador para exibição do Produto no ComboBox
        cbItemEspecifico.setConverter(new StringConverter<>() {
            @Override
            public String toString(Produto produto) {
                if (produto == null) return "Todos os itens";
                String tipo = (produto.getTipoItem() != null) ? produto.getTipoItem().toString() : "ITEM";
                return "[" + tipo + "] " + produto.getDescricao();
            }

            @Override
            public Produto fromString(String string) {
                return null;
            }
        });

        // Carrega o combo secundário com todos os itens
        atualizarComboItensEspecificos("TODOS");

        // Listeners reativos para atualizar o relatório ao alterar os filtros
        cbTipoItem.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                atualizarComboItensEspecificos(newVal);
                processarCalculosGraficos();
            }
        });

        cbItemEspecifico.valueProperty().addListener((obs, oldVal, newVal) -> processarCalculosGraficos());

        if (dpDataInicio != null) {
            dpDataInicio.valueProperty().addListener((obs, oldVal, newVal) -> processarCalculosGraficos());
        }
        if (dpDataFim != null) {
            dpDataFim.valueProperty().addListener((obs, oldVal, newVal) -> processarCalculosGraficos());
        }
    }

    private void atualizarComboItensEspecificos(String tipoSelecionado) {
        List<Produto> todosProdutos = produtoService.listarTodos();
        ObservableList<Produto> filtrados = FXCollections.observableArrayList();

        // Opção nula representa "Todos os itens"
        filtrados.add(null);

        if ("PRODUTO".equalsIgnoreCase(tipoSelecionado)) {
            filtrados.addAll(todosProdutos.stream()
                    .filter(p -> p.getTipoItem() == TipoItem.PRODUTO)
                    .toList());
        } else if ("SERVICO".equalsIgnoreCase(tipoSelecionado)) {
            filtrados.addAll(todosProdutos.stream()
                    .filter(p -> p.getTipoItem() == TipoItem.SERVICO)
                    .toList());
        } else {
            filtrados.addAll(todosProdutos);
        }

        cbItemEspecifico.setItems(filtrados);
    }

    @FXML
    public void onAtualizarRelatorio() {
        processarCalculosGraficos();
    }

    @FXML
    public void onLimparFiltros() {
        if (dpDataInicio != null) dpDataInicio.setValue(null);
        if (dpDataFim != null) dpDataFim.setValue(null);
        cbTipoItem.setValue("TODOS");
        cbItemEspecifico.setValue(null);
        processarCalculosGraficos();
    }

    private void processarCalculosGraficos() {
        LocalDate inicio = (dpDataInicio != null) ? dpDataInicio.getValue() : null;
        LocalDate fim = (dpDataFim != null) ? dpDataFim.getValue() : null;

        // Validação simples de datas
        if (inicio != null && fim != null && inicio.isAfter(fim)) {
            limparIndicadores();
            return;
        }

        // Busca otimizada por período
        List<Venda> vendasNoPeriodo;
        if (inicio != null || fim != null) {
            LocalDateTime inicioDT = (inicio != null) ? inicio.atStartOfDay() : LocalDateTime.of(1970, 1, 1, 0, 0);
            LocalDateTime fimDT = (fim != null) ? fim.atTime(LocalTime.MAX) : LocalDateTime.now();
            vendasNoPeriodo = vendaService.buscarPorPeriodo(inicioDT, fimDT);
        } else {
            vendasNoPeriodo = vendaService.listarTodas();
        }

        if (vendasNoPeriodo == null || vendasNoPeriodo.isEmpty()) {
            limparIndicadores();
            return;
        }

        // Filtragem de Itens por TipoItem enum e Item Específico
        String tipoFiltro = cbTipoItem.getValue();
        Produto itemFiltro = cbItemEspecifico.getValue();

        List<ItemVenda> itensFiltrados = vendasNoPeriodo.stream()
                .filter(v -> v.getItens() != null)
                .flatMap(v -> v.getItens().stream())
                .filter(i -> i.getProduto() != null)
                .filter(i -> {
                    // Valida tipo pelo Enum de forma segura
                    TipoItem tipoProd = i.getProduto().getTipoItem();
                    if ("PRODUTO".equalsIgnoreCase(tipoFiltro) && tipoProd != TipoItem.PRODUTO) return false;
                    if ("SERVICO".equalsIgnoreCase(tipoFiltro) && tipoProd != TipoItem.SERVICO) return false;

                    // Valida produto específico
                    if (itemFiltro != null && !Objects.equals(i.getProduto().getId(), itemFiltro.getId())) return false;

                    return true;
                })
                .toList();

        if (itensFiltrados.isEmpty()) {
            limparIndicadores();
            return;
        }

        // Cálculos Financeiros (Receita Total, Custo/Despesas, Lucro Neto)
        BigDecimal receitaTotal = itensFiltrados.stream()
                .map(i -> (i.getSubtotal() != null) ? i.getSubtotal() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal custoTotal = itensFiltrados.stream()
                .map(i -> {
                    BigDecimal precoCusto = (i.getProduto().getPrecoCusto() != null) ? i.getProduto().getPrecoCusto() : BigDecimal.ZERO;
                    BigDecimal qtd = (i.getQuantidade() != null) ? i.getQuantidade() : BigDecimal.ZERO;
                    return precoCusto.multiply(qtd);
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal saldoNeto = receitaTotal.subtract(custoTotal);

        if (lblReceitaTotal != null) lblReceitaTotal.setText(currencyFormatter.format(receitaTotal));
        if (lblDespesasTotal != null) lblDespesasTotal.setText(currencyFormatter.format(custoTotal));
        if (lblSaldoNeto != null) lblSaldoNeto.setText(currencyFormatter.format(saldoNeto));

        // Gráfico de Barras (Receita por Período / Dia com ordenação temporal)
        if (barChartVendas != null) {
            barChartVendas.getData().clear();
            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("Receita (R$)");

            // TreeMap garante ordenação cronológica das datas no gráfico
            Map<LocalDate, BigDecimal> faturamentoPorDia = new TreeMap<>();

            for (ItemVenda item : itensFiltrados) {
                if (item.getVenda() != null && item.getVenda().getDataHora() != null) {
                    LocalDate dia = item.getVenda().getDataHora().toLocalDate();
                    BigDecimal subtotal = (item.getSubtotal() != null) ? item.getSubtotal() : BigDecimal.ZERO;
                    faturamentoPorDia.put(dia, faturamentoPorDia.getOrDefault(dia, BigDecimal.ZERO).add(subtotal));
                }
            }

            faturamentoPorDia.forEach((dia, total) -> 
                serie.getData().add(new XYChart.Data<>(dia.format(fmtExibicaoDia), total))
            );

            barChartVendas.getData().add(serie);
        }

        // Gráfico de Pizza (Quantidade vendida por descrição de item)
        if (pieChartMaisVendidos != null) {
            pieChartMaisVendidos.getData().clear();

            Map<String, Double> qtdPorDescricao = new HashMap<>();
            for (ItemVenda item : itensFiltrados) {
                String desc = item.getProduto().getDescricao();
                double qtd = (item.getQuantidade() != null) ? item.getQuantidade().doubleValue() : 0.0;
                qtdPorDescricao.put(desc, qtdPorDescricao.getOrDefault(desc, 0.0) + qtd);
            }

            ObservableList<PieChart.Data> dadosPizza = FXCollections.observableArrayList();
            qtdPorDescricao.forEach((desc, qtd) -> {
                if (qtd > 0) {
                    dadosPizza.add(new PieChart.Data(desc + " (" + qtd.intValue() + ")", qtd));
                }
            });

            pieChartMaisVendidos.setData(dadosPizza);
        }
    }

    private void limparIndicadores() {
        if (lblReceitaTotal != null) lblReceitaTotal.setText("R$ 0,00");
        if (lblDespesasTotal != null) lblDespesasTotal.setText("R$ 0,00");
        if (lblSaldoNeto != null) lblSaldoNeto.setText("R$ 0,00");
        if (barChartVendas != null) barChartVendas.getData().clear();
        if (pieChartMaisVendidos != null) pieChartMaisVendidos.getData().clear();
    }
}