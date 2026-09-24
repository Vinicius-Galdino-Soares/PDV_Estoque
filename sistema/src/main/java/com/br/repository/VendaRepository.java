package com.br.repository;

import com.br.model.Venda;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VendaRepository extends JpaRepository<Venda, Long> {

    // Método derivado pelo Spring Data JPA
    List<Venda> findByDataHoraBetweenOrderByDataHoraDesc(LocalDateTime inicio, LocalDateTime fim);

    // Consulta otimizada com JOIN FETCH para carregar todas as vendas com itens e produtos sem LazyInitializationException
    @Query("SELECT DISTINCT v FROM Venda v " +
           "LEFT JOIN FETCH v.itens i " +
           "LEFT JOIN FETCH i.produto " +
           "ORDER BY v.dataHora DESC")
    List<Venda> findAllComItensEProdutos();

    // Consulta otimizada por período de datas com itens e produtos pré-carregados
    @Query("SELECT DISTINCT v FROM Venda v " +
           "LEFT JOIN FETCH v.itens i " +
           "LEFT JOIN FETCH i.produto " +
           "WHERE v.dataHora BETWEEN :inicio AND :fim " +
           "ORDER BY v.dataHora DESC")
    List<Venda> findByDataHoraBetweenComItens(@Param("inicio") LocalDateTime inicio, 
                                             @Param("fim") LocalDateTime fim);
}