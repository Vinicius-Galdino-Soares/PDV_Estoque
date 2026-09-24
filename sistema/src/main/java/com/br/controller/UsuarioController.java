package com.br.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;

@Component
public class UsuarioController {

    // Campos do Formulário
    @FXML private TextField txtNome;
    @FXML private TextField txtLogin;
    @FXML private PasswordField txtSenha;
    @FXML private ComboBox<String> cbCargo;
    @FXML private CheckBox chkAtivo;

    // Checkboxes de Permissões aos Módulos
    @FXML private CheckBox chkPermissaoPdv;
    @FXML private CheckBox chkPermissaoItens;
    @FXML private CheckBox chkPermissaoEstoque;
    @FXML private CheckBox chkPermissaoKits;
    @FXML private CheckBox chkPermissaoFinanceiro;
    @FXML private CheckBox chkPermissaoUsuarios;

    // Botões
    @FXML private Button btnNovo;
    @FXML private Button btnSalvar;
    @FXML private Button btnExcluir;

    // Tabela e Busca
    @FXML private TextField txtPesquisa;
    @FXML private TableView<?> tblUsuarios;
    @FXML private TableColumn<?, ?> colId;
    @FXML private TableColumn<?, ?> colNome;
    @FXML private TableColumn<?, ?> colLogin;
    @FXML private TableColumn<?, ?> colCargo;
    @FXML private TableColumn<?, ?> colStatus;

    @FXML
    public void initialize() {
        // Inicialização de valores padrões nos componentes
    }

    @FXML
    private void onNovo() {
        limparFormulario();
    }

    @FXML
    private void onSalvar() {
        // Regra para persistir usuário e suas permissões associadas
    }

    @FXML
    private void onExcluir() {
        // Regra para excluir ou inativar o usuário selecionado
    }

    private void limparFormulario() {
        txtNome.clear();
        txtLogin.clear();
        txtSenha.clear();
        chkAtivo.setSelected(true);

        chkPermissaoPdv.setSelected(false);
        chkPermissaoItens.setSelected(false);
        chkPermissaoEstoque.setSelected(false);
        chkPermissaoKits.setSelected(false);
        chkPermissaoFinanceiro.setSelected(false);
        chkPermissaoUsuarios.setSelected(false);
    }
}