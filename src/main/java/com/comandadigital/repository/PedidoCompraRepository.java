package com.comandadigital.repository;

import com.comandadigital.entity.PedidoCompra;
import com.comandadigital.enums.StatusPedidoCompra;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface PedidoCompraRepository extends JpaRepository<PedidoCompra, Long> {

    Page<PedidoCompra> findAllByStatus(StatusPedidoCompra status, Pageable pageable);

    Page<PedidoCompra> findAllByFornecedorId(Long fornecedorId, Pageable pageable);

    // Carrega compra com itens e ingredientes (evita N+1)
    @Query("""
        SELECT pc FROM PedidoCompra pc
        JOIN FETCH pc.itens i
        JOIN FETCH i.ingrediente
        JOIN FETCH pc.fornecedor
        WHERE pc.id = :id
    """)
    Optional<PedidoCompra> findByIdComItens(@Param("id") Long id);
}
