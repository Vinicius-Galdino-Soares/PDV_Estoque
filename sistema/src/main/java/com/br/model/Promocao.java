package com.br.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tb_promocao")
public class Promocao implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nome;

    @Column(name = "codigo_ean", length = 50)
    private String codigoEan; // Opcional (Código de Barras do Kit)

    @Column(name = "quantidade_minima")
    private Integer quantidadeMinima = 1; // Mantido para compatibilidade com o banco de dados

    @Column(name = "preco_promocional", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoPromocional;

    private Boolean ativo = true;

    @OneToMany(mappedBy = "promocao", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<KitPromocional> itens = new ArrayList<>();

    public Promocao() {}

    // Getters e Setters
    public Long getId() { 
        return id; 
    }
    
    public void setId(Long id) { 
        this.id = id; 
    }

    public String getNome() { 
        return nome; 
    }
    
    public void setNome(String nome) { 
        this.nome = nome; 
    }

    public String getCodigoEan() { 
        return codigoEan; 
    }
    
    public void setCodigoEan(String codigoEan) { 
        this.codigoEan = codigoEan; 
    }

    public Integer getQuantidadeMinima() { 
        return quantidadeMinima; 
    }
    
    public void setQuantidadeMinima(Integer quantidadeMinima) { 
        this.quantidadeMinima = (quantidadeMinima != null) ? quantidadeMinima : 1; 
    }

    public BigDecimal getPrecoPromocional() { 
        return precoPromocional; 
    }
    
    public void setPrecoPromocional(BigDecimal precoPromocional) { 
        this.precoPromocional = precoPromocional; 
    }

    public Boolean getAtivo() { 
        return ativo; 
    }
    
    public void setAtivo(Boolean ativo) { 
        this.ativo = ativo; 
    }

    public List<KitPromocional> getItens() { 
        return itens; 
    }
    
    public void setItens(List<KitPromocional> itens) { 
        this.itens = itens; 
    }

    public void adicionarItem(Produto produto, BigDecimal quantidade) {
        KitPromocional item = new KitPromocional(this, produto, quantidade);
        this.itens.add(item);
    }

    public void removerItem(KitPromocional item) {
        this.itens.remove(item);
        item.setPromocao(null);
    }
}