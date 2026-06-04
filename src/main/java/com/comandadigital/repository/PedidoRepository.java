package com.comandadigital.repository;

import com.comandadigital.entity.Pedido;
import com.comandadigital.enums.StatusPedido;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    // Cliente: meus pedidos paginados (RF-008)
    Page<Pedido> findAllByUsuarioIdOrderByCriadoEmDesc(Long usuarioId, Pageable pageable);

    // Cozinha/Admin: fila por status paginada (RF-019)
    Page<Pedido> findAllByStatusOrderByCriadoEmAsc(StatusPedido status, Pageable pageable);

    // Admin: todos os pedidos com filtros opcionais (RF-019)
    @Query("""
        SELECT p FROM Pedido p
        WHERE (:status IS NULL OR p.status = :status)
          AND (:inicio IS NULL OR p.criadoEm >= :inicio)
          AND (:fim    IS NULL OR p.criadoEm <= :fim)
        ORDER BY p.criadoEm DESC
    """)
    Page<Pedido> findAllComFiltros(
        @Param("status") StatusPedido status,
        @Param("inicio") LocalDateTime inicio,
        @Param("fim")    LocalDateTime fim,
        Pageable pageable
    );

    // Detalhe com itens e pratos (evita N+1)
    @Query("""
        SELECT p FROM Pedido p
        JOIN FETCH p.itens i
        JOIN FETCH i.prato
        WHERE p.id = :id
    """)
    Optional<Pedido> findByIdComItens(@Param("id") Long id);

    // Dashboard: faturamento do dia (RF-034)
    @Query("""
        SELECT COALESCE(SUM(p.valorTotal), 0)
        FROM Pedido p
        WHERE p.status = 'FINALIZADO'
          AND p.criadoEm >= :inicio
          AND p.criadoEm <= :fim
    """)
    java.math.BigDecimal calcularFaturamento(
        @Param("inicio") LocalDateTime inicio,
        @Param("fim")    LocalDateTime fim
    );

    // Dashboard: contagem de pedidos do dia (RF-034)
    @Query("""
        SELECT COUNT(p)
        FROM Pedido p
        WHERE p.status != 'CANCELADO'
          AND p.criadoEm >= :inicio
          AND p.criadoEm <= :fim
    """)
    Long contarPedidosDia(
        @Param("inicio") LocalDateTime inicio,
        @Param("fim")    LocalDateTime fim
    );

    // Dashboard: pendentes (RF-034)
    Long countByStatus(StatusPedido status);
}
