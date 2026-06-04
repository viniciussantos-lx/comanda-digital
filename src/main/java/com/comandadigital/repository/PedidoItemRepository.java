package com.comandadigital.repository;

import com.comandadigital.entity.PedidoItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PedidoItemRepository extends JpaRepository<PedidoItem, Long> {

    /**
     * Top 5 pratos mais vendidos por quantidade (RF-035).
     * Retorna array: [pratoId, pratoNome, fotoUrl, totalVendido, faturamento]
     * Filtrável por período.
     */
    @Query("""
        SELECT
            pi.prato.id,
            pi.prato.nome,
            pi.prato.fotoUrl,
            SUM(pi.quantidade)    AS totalVendido,
            SUM(pi.subtotal)      AS faturamento
        FROM PedidoItem pi
        JOIN pi.pedido p
        WHERE p.status = 'FINALIZADO'
          AND (:inicio IS NULL OR p.criadoEm >= :inicio)
          AND (:fim    IS NULL OR p.criadoEm <= :fim)
        GROUP BY pi.prato.id, pi.prato.nome, pi.prato.fotoUrl
        ORDER BY totalVendido DESC
        LIMIT 5
    """)
    List<Object[]> findTopPratos(
        @Param("inicio") LocalDateTime inicio,
        @Param("fim")    LocalDateTime fim
    );
}
