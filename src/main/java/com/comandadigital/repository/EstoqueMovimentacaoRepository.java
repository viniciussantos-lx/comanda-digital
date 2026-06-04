package com.comandadigital.repository;

import com.comandadigital.entity.EstoqueMovimentacao;
import com.comandadigital.enums.TipoMovimentacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EstoqueMovimentacaoRepository extends JpaRepository<EstoqueMovimentacao, Long> {

    // Histórico paginado por ingrediente (RF-033)
    Page<EstoqueMovimentacao> findAllByIngredienteIdOrderByCriadoEmDesc(
        Long ingredienteId, Pageable pageable
    );

    // Histórico filtrado por tipo
    Page<EstoqueMovimentacao> findAllByIngredienteIdAndTipoOrderByCriadoEmDesc(
        Long ingredienteId, TipoMovimentacao tipo, Pageable pageable
    );

    // Todas as saídas de um pedido (para estorno)
    @Query("""
        SELECT m FROM EstoqueMovimentacao m
        WHERE m.pedido.id = :pedidoId
          AND m.tipo = 'SAIDA'
    """)
    List<EstoqueMovimentacao> findSaidasByPedidoId(@Param("pedidoId") Long pedidoId);
}
