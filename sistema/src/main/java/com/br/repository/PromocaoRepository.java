package com.br.repository;

import com.br.model.Promocao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PromocaoRepository extends JpaRepository<Promocao, Long> {

    List<Promocao> findByAtivoTrue();

    // Busca promoção ativa pelo código EAN do kit
    Optional<Promocao> findByCodigoEanAndAtivoTrue(String codigoEan);

    // Busca promoções ativas que contenham determinado produto em seus itens
    @Query("SELECT DISTINCT p FROM Promocao p JOIN p.itens i WHERE i.produto.id = :produtoId AND p.ativo = true")
    List<Promocao> findByProdutoIdInItensAndAtivoTrue(@Param("produtoId") Long produtoId);
}