package com.br.controller;

import com.br.model.Usuario;
import com.br.service.UsuarioService;
import com.br.util.SessaoUsuario;
import com.br.util.StageManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LoginController {

    @FXML private TextField txtUsuario;
    @FXML private PasswordField txtSenha;
    @FXML private Label lblMensagemErro;
    @FXML private Button btnEntrar;

    private final UsuarioService usuarioService;
    private final StageManager stageManager;

    public LoginController(UsuarioService usuarioService, StageManager stageManager) {
        this.usuarioService = usuarioService;
        this.stageManager = stageManager;
    }

    @FXML
    public void initialize() {
        if (lblMensagemErro != null) {
            lblMensagemErro.setVisible(false);
            lblMensagemErro.setText("");
        }
    }

    @FXML
    public void onEntrar() {
        String login = txtUsuario.getText() != null ? txtUsuario.getText().trim() : "";
        String senha = txtSenha.getText() != null ? txtSenha.getText().trim() : "";

        if (login.isEmpty() || senha.isEmpty()) {
            exibirErro("Informe o usuário e a senha.");
            return;
        }

        Optional<Usuario> usuarioOpt = usuarioService.autenticar(login, senha);

        if (usuarioOpt.isPresent()) {
            // Salva o usuário autenticado na sessão global
            SessaoUsuario.getInstance().setUsuarioLogado(usuarioOpt.get());
            
            // Redireciona para a tela principal
            stageManager.switchScene("/fxml/main.fxml", "SISTEMA PDV & GESTÃO");
        } else {
            exibirErro("Usuário ou senha inválidos.");
        }
    }

    private void exibirErro(String mensagem) {
        if (lblMensagemErro != null) {
            lblMensagemErro.setText(mensagem);
            lblMensagemErro.setVisible(true);
        }
    }
}