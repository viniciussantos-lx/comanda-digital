package com.comandadigital.repository;

import com.comandadigital.entity.Ingrediente;
import com.comandadigital.enums.StatusGeral;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

    Page<Ingrediente> findAllByStatus(StatusGeral status, Pageable pageable);

    // Saldo atual de um ingrediente (RF-031)
    @Query("""
        SELECT COALESCE(
            SUM(CASE
                WHEN m.tipo = 'ENTRADA'  THEN  m.quantidade
                WHEN m.tipo = 'SAIDA'    THEN -m.quantidade
                WHEN m.tipo = 'ESTORNO'  THEN  m.quantidade
                ELSE 0
            END),
            0
        )
        FROM EstoqueMovimentacao m
        WHERE m.ingrediente.id = :ingredienteId
    """)
    BigDecimal calcularSaldoEstoque(@Param("ingredienteId") Long ingredienteId);

    // Alertas: ingredientes com saldo <= estoqueMinimo (RF-032)
    @Query("""
        SELECT i FROM Ingrediente i
        WHERE i.status = 'ATIVO'
          AND i.estoqueMinimo IS NOT NULL
          AND i.estoqueMinimo > 0
          AND (
            SELECT COALESCE(SUM(
                CASE WHEN m.tipo = 'ENTRADA' THEN m.quantidade
                     WHEN m.tipo = 'SAIDA'   THEN -m.quantidade
                     WHEN m.tipo = 'ESTORNO' THEN m.quantidade
                     ELSE 0 END
            ), 0)
            FROM EstoqueMovimentacao m WHERE m.ingrediente = i
          ) <= i.estoqueMinimo
    """)
    List<Ingrediente> findIngredientesAbaixoMinimo();

    // Contagem de alertas para o dashboard (RF-034, RF-036)
    @Query("""
        SELECT COUNT(i) FROM Ingrediente i
        WHERE i.status = 'ATIVO'
          AND i.estoqueMinimo IS NOT NULL
          AND i.estoqueMinimo > 0
          AND (
            SELECT COALESCE(SUM(
                CASE WHEN m.tipo = 'ENTRADA' THEN m.quantidade
                     WHEN m.tipo = 'SAIDA'   THEN -m.quantidade
                     WHEN m.tipo = 'ESTORNO' THEN m.quantidade
                     ELSE 0 END
            ), 0)
            FROM EstoqueMovimentacao m WHERE m.ingrediente = i
          ) <= i.estoqueMinimo
    """)
    Long countIngredientesAbaixoMinimo();
}
