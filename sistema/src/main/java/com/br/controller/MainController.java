package com.br.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class MainController {

    @FXML private Label lblNomeUsuario;
    @FXML private Label lblCargoUsuario;
    @FXML private Button btnSair;

    // Botões dos Módulos
    @FXML private Button btnModuloPdv;
    @FXML private Button btnModuloItens;
    @FXML private Button btnModuloEstoque;
    @FXML private Button btnModuloKits;
    @FXML private Button btnModuloFinanceiro;
    @FXML private Button btnModuloUsuarios;

    // Área Central Dinâmica
    @FXML private StackPane conteudoArea;

    private final ApplicationContext springContext;

    public MainController(ApplicationContext springContext) {
        this.springContext = springContext;
    }

    @FXML
    public void initialize() {
        onAbrirPdv();
    }

    private void carregarView(String fxmlPath) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
            
            // Injeção de dependência dos Controllers via Spring
            fxmlLoader.setControllerFactory(springContext::getBean);

            Node node = fxmlLoader.load();
            
            conteudoArea.getChildren().clear();
            conteudoArea.getChildren().add(node);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Erro ao carregar a tela FXML: " + fxmlPath);
        }
    }

    // Handlers do Menu Lateral
    @FXML
    private void onAbrirPdv() {
        carregarView("/fxml/pdv.fxml");
    }

    @FXML
    private void onAbrirItensServicos() {
        carregarView("/fxml/itens_servicos.fxml");
    }

    @FXML
    private void onAbrirEstoque() {
        carregarView("/fxml/estoque.fxml");
    }

    @FXML
    private void onAbrirKitsPromocoes() {
        carregarView("/fxml/kits_promocoes.fxml");
    }

    @FXML
    private void onAbrirFinanceiro() {
        // Redireciona para o arquivo FXML do relatório atualizado
        carregarView("/fxml/Relatorio_vendas.fxml");
    }

    @FXML
    private void onAbrirUsuarios() {
        carregarView("/fxml/usuarios.fxml");
    }

    @FXML
    private void onSair() {
        // Ação para deslogar
    }

    public void configurarPermissoesModulo(boolean temPdv, boolean temItens, boolean temEstoque, 
                                           boolean temKits, boolean temFinanceiro, boolean temUsuarios) {
        btnModuloPdv.setVisible(temPdv);
        btnModuloPdv.setManaged(temPdv);

        btnModuloItens.setVisible(temItens);
        btnModuloItens.setManaged(temItens);

        btnModuloEstoque.setVisible(temEstoque);
        btnModuloEstoque.setManaged(temEstoque);

        btnModuloKits.setVisible(temKits);
        btnModuloKits.setManaged(temKits);

        btnModuloFinanceiro.setVisible(temFinanceiro);
        btnModuloFinanceiro.setManaged(temFinanceiro);

        btnModuloUsuarios.setVisible(temUsuarios);
        btnModuloUsuarios.setManaged(temUsuarios);
    }
}