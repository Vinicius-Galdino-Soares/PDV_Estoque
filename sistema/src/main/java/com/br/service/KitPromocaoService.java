package com.br.service;

import com.br.model.KitPromocional;
import com.br.model.Promocao;
import com.br.repository.PromocaoRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class KitPromocaoService {

    private final PromocaoRepository promocaoRepository;

    public KitPromocaoService(PromocaoRepository promocaoRepository) {
        this.promocaoRepository = promocaoRepository;
    }

    public Promocao salvar(Promocao promocao) {
        return promocaoRepository.save(promocao);
    }

    public List<Promocao> listarTodas() {
        return promocaoRepository.findAll();
    }

    public List<Promocao> listarAtivas() {
        return promocaoRepository.findByAtivoTrue();
    }

    public Optional<Promocao> buscarPorId(Long id) {
        return promocaoRepository.findById(id);
    }

    public Optional<Promocao> buscarPorCodigoEan(String codigoEan) {
        if (codigoEan == null || codigoEan.isBlank()) {
            return Optional.empty();
        }
        return promocaoRepository.findByCodigoEanAndAtivoTrue(codigoEan);
    }

    public void alternarStatus(Long id) {
        promocaoRepository.findById(id).ifPresent(promocao -> {
            promocao.setAtivo(!promocao.getAtivo());
            promocaoRepository.save(promocao);
        });
    }
}