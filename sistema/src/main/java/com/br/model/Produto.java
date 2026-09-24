package com.br.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "tb_produto")
public class Produto implements Serializable {

    public enum TipoItem {
        PRODUTO, SERVICO
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_item", nullable = false)
    private TipoItem tipoItem = TipoItem.PRODUTO;

    @Column(name = "codigo_barras", length = 50)
    private String codigoBarras; // Agora pode ser nulo se for Serviço

    @Column(nullable = false, length = 100)
    private String descricao;

    @Column(name = "preco_venda", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoVenda;

    @Column(name = "estoque_atual", precision = 10, scale = 3)
    private BigDecimal estoqueAtual = BigDecimal.ZERO;

    private Boolean ativo = true;

    // Getters e Setters
    public TipoItem getTipoItem() {
        return tipoItem;
    }

    public void setTipoItem(TipoItem tipoItem) {
        this.tipoItem = tipoItem;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigoBarras() {
        return codigoBarras;
    }

    public void setCodigoBarras(String codigoBarras) {
        this.codigoBarras = codigoBarras;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public BigDecimal getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(BigDecimal precoVenda) {
        this.precoVenda = precoVenda;
    }

    public BigDecimal getEstoqueAtual() {
        return estoqueAtual;
    }

    public void setEstoqueAtual(BigDecimal estoqueAtual) {
        this.estoqueAtual = estoqueAtual;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    @Column(name = "preco_custo", precision = 10, scale = 2)
    private BigDecimal precoCusto = BigDecimal.ZERO;

    public BigDecimal getPrecoCusto() {
        return precoCusto != null ? precoCusto : BigDecimal.ZERO;
    }

    public void setPrecoCusto(BigDecimal precoCusto) {
        this.precoCusto = (precoCusto != null) ? precoCusto : BigDecimal.ZERO;
    }
}