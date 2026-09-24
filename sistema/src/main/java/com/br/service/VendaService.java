package com.br.service;

import com.br.model.ItemVenda;
import com.br.model.Produto;
import com.br.model.Usuario;
import com.br.model.Venda;
import com.br.repository.ProdutoRepository;
import com.br.repository.VendaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ProdutoRepository produtoRepository;

    // Injeção de dependências por construtor (Boa prática recomendada pelo Spring)
    public VendaService(VendaRepository vendaRepository, ProdutoRepository produtoRepository) {
        this.vendaRepository = vendaRepository;
        this.produtoRepository = produtoRepository;
    }

    /**
     * Registra e finaliza uma nova venda no PDV.
     * Aceita qualquer List<ItemVenda> (incluindo ObservableList e ArrayList).
     */
    @Transactional
    public Venda finalizarVenda(Usuario usuario, List<ItemVenda> itens) {
        if (itens == null || itens.isEmpty()) {
            throw new IllegalArgumentException("A venda não pode ser finalizada sem itens.");
        }

        Venda venda = new Venda();
        venda.setUsuario(usuario);
        venda.setDataHora(LocalDateTime.now());

        List<ItemVenda> listaItens = new ArrayList<>();
        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemVenda item : itens) {
            Produto produto = item.getProduto();

            // 1. Validação simples de estoque
            if (produto != null && produto.getEstoqueAtual() != null) {
                if (produto.getEstoqueAtual().compareTo(item.getQuantidade()) < 0) {
                    throw new IllegalStateException("Estoque insuficiente para o produto: " + produto.getDescricao());
                }
                // 2. Baixa no estoque
                produto.setEstoqueAtual(produto.getEstoqueAtual().subtract(item.getQuantidade()));
                produtoRepository.save(produto);
            }

            // 3. Vincula o item à venda
            item.setVenda(venda);

            // 4. Garante que o subtotal esteja devidamente calculado
            BigDecimal subtotal = (item.getSubtotal() != null) 
                    ? item.getSubtotal() 
                    : item.getPrecoUnitario().multiply(item.getQuantidade());
            item.setSubtotal(subtotal);

            listaItens.add(item);
            valorTotal = valorTotal.add(subtotal);
        }

        venda.setItens(listaItens);
        venda.setValorTotal(valorTotal);

        return vendaRepository.save(venda);
    }

    @Transactional
    public Venda salvar(Venda venda) {
        return vendaRepository.save(venda);
    }

    @Transactional(readOnly = true)
    public List<Venda> listarTodas() {
        return vendaRepository.findAllComItensEProdutos();
    }

    @Transactional(readOnly = true)
    public Optional<Venda> buscarPorId(Long id) {
        return vendaRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Venda> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null) {
            return listarTodas();
        }
        return vendaRepository.findByDataHoraBetweenComItens(inicio, fim);
    }

    @Transactional
    public void deletarPorId(Long id) {
        vendaRepository.deleteById(id);
    }
}