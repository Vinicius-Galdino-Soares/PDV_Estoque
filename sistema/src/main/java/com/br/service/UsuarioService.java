package com.br.service;

import com.br.model.Usuario;
import com.br.repository.UsuarioRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    public Optional<Usuario> autenticar(String login, String senhaDigitada) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByLogin(login);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            
            if (!usuario.getAtivo()) {
                return Optional.empty();
            }

            // 1. Tenta validar via BCrypt
            try {
                if (passwordEncoder.matches(senhaDigitada, usuario.getSenha())) {
                    return Optional.of(usuario);
                }
            } catch (IllegalArgumentException e) {
                // Se a hash salva no banco não estiver no formato BCrypt
            }

            // 2. Fallback: Comparação direta em texto puro
            if (senhaDigitada.equals(usuario.getSenha())) {
                return Optional.of(usuario);
            }
        }

        return Optional.empty();
    }

    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        return usuarioRepository.findByLogin(login);
    }
}