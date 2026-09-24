package com.br.util;

import com.br.model.Usuario;

public class SessaoUsuario {

    private static SessaoUsuario instance;
    private Usuario usuarioLogado;

    private SessaoUsuario() {}

    public static synchronized SessaoUsuario getInstance() {
        if (instance == null) {
            instance = new SessaoUsuario();
        }
        return instance;
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public void setUsuarioLogado(Usuario usuario) {
        this.usuarioLogado = usuario;
    }

    public void encerrarSessao() {
        this.usuarioLogado = null;
    }

    public boolean isAutenticado() {
        return usuarioLogado != null;
    }
}