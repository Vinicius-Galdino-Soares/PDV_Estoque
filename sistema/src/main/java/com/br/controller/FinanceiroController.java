package com.br.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;

@Component
public class FinanceiroController {

    // Cards de Resumo
    @FXML private Label lblTotalEntradas;
    @FXML private Label lblTotalSaidas;
    @FXML private Label lblSaldoCaixa;

    // Campos do Formulário
    @FXML private ComboBox<String> cbTipoLancamento;
    @FXML private TextField txtDescricao;
    @FXML private TextField txtValor;
    @FXML private ComboBox<String> cbFormaPagamento;
    @FXML private DatePicker dpDataLancamento;
    @FXML private TextArea txtObservacao;
    @FXML private Button btnSalvarLancamento;

    // Filtros e Extrato
    @FXML private DatePicker dpFiltroInicio;
    @FXML private DatePicker dpFiltroFim;
    @FXML private ComboBox<String> cbFiltroTipoExtrato;
    @FXML private Button btnFiltrar;
    @FXML private TableView<?> tblLancamentos;
    @FXML private TableColumn<?, ?> colData;
    @FXML private TableColumn<?, ?> colDescricao;
    @FXML private TableColumn<?, ?> colTipo;
    @FXML private TableColumn<?, ?> colFormaPagto;
    @FXML private TableColumn<?, ?> colValor;

    @FXML
    public void initialize() {
        if (cbTipoLancamento != null) {
            cbTipoLancamento.getItems().addAll("RECEITA (Entrada)", "DESPESA (Saída)");
        }

        if (cbFormaPagamento != null) {
            cbFormaPagamento.getItems().addAll("Dinheiro", "Cartão de Crédito", "Cartão de Débito", "PIX", "Boleto", "Outros");
        }

        if (cbFiltroTipoExtrato != null) {
            cbFiltroTipoExtrato.getItems().addAll("Todos", "RECEITA", "DESPESA");
        }
    }

    @FXML
    private void onSalvarLancamento() {
        // Lógica para persistir o lançamento no banco de dados e recalcular totais
    }

    @FXML
    private void onFiltrar() {
        // Lógica para filtrar as movimentações pela faixa de data e tipo selecionados
    }
}