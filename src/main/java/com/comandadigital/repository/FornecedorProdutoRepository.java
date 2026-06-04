package com.comandadigital.repository;

// ── FornecedorProdutoRepository ───────────────────────────────────────────────
// Arquivo: repository/FornecedorProdutoRepository.java

import com.comandadigital.entity.FornecedorProduto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FornecedorProdutoRepository extends JpaRepository<FornecedorProduto, Long> {

    List<FornecedorProduto> findAllByFornecedorId(Long fornecedorId);

    // Cotação comparativa: todos os fornecedores de um ingrediente (RF-023)
    @Query("""
        SELECT fp FROM FornecedorProduto fp
        JOIN FETCH fp.fornecedor f
        JOIN FETCH fp.ingrediente i
        WHERE fp.ingrediente.id = :ingredienteId
          AND f.status = 'ATIVO'
        ORDER BY fp.preco ASC
    """)
    List<FornecedorProduto> findCotacaoByIngredienteId(@Param("ingredienteId") Long ingredienteId);

    Optional<FornecedorProduto> findByFornecedorIdAndIngredienteId(Long fornecedorId, Long ingredienteId);

    boolean existsByFornecedorIdAndIngredienteId(Long fornecedorId, Long ingredienteId);
}
