package com.br.service;

import com.br.model.Produto;
import com.br.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class ProdutoService {

    private final ProdutoRepository produtoRepository;

    public ProdutoService(ProdutoRepository produtoRepository) {
        this.produtoRepository = produtoRepository;
    }

    public List<Produto> listarTodos() {
        return produtoRepository.findAll();
    }

    public Optional<Produto> buscarPorId(Long id) {
        return produtoRepository.findById(id);
    }

    public Optional<Produto> buscarPorCodigoBarras(String codigoBarras) {
        return produtoRepository.findByCodigoBarrasAndAtivoTrue(codigoBarras);
    }

    @Transactional
    public Produto salvar(Produto produto) {
        if (produto.getPrecoVenda() == null || produto.getPrecoVenda().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O preço de venda deve ser maior que zero.");
        }
        
        if (produto.getEstoqueAtual() == null) {
            produto.setEstoqueAtual(BigDecimal.ZERO);
        }

        return produtoRepository.save(produto);
    }

    @Transactional
    public void darBaixaEstoque(Long produtoId, BigDecimal quantidade) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + produtoId));

        if (produto.getEstoqueAtual().compareTo(quantidade) < 0) {
            throw new IllegalStateException("Estoque insuficiente para o produto: " + produto.getDescricao());
        }

        produto.setEstoqueAtual(produto.getEstoqueAtual().subtract(quantidade));
        produtoRepository.save(produto);
    }

    @Transactional
    public void reporEstoque(Long produtoId, BigDecimal quantidade) {
        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new IllegalArgumentException("Produto não encontrado com ID: " + produtoId));

        produto.setEstoqueAtual(produto.getEstoqueAtual().add(quantidade));
        produtoRepository.save(produto);
    }

    @Transactional
    public void alternarStatusAtivo(Long id) {
        produtoRepository.findById(id).ifPresent(produto -> {
            produto.setAtivo(!produto.getAtivo());
            produtoRepository.save(produto);
        });
    }
}