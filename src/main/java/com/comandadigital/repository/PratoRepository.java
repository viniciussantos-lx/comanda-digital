package com.comandadigital.repository;

// ── PratoRepository ──────────────────────────────────────────────────────────
// Arquivo: repository/PratoRepository.java

import com.comandadigital.entity.Prato;
import com.comandadigital.enums.StatusPrato;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PratoRepository extends JpaRepository<Prato, Long> {

    // Cardápio público: apenas ATIVO — sem paginação (lista completa para o cardápio)
    @Query("SELECT p FROM Prato p LEFT JOIN FETCH p.fichaTecnica WHERE p.status = 'ATIVO'")
    List<Prato> findAllAtivosComFichaTecnica();

    // Admin: todos os pratos paginados com filtro opcional de status
    Page<Prato> findAllByStatus(StatusPrato status, Pageable pageable);

    // Admin: todos os pratos paginados sem filtro
    Page<Prato> findAll(Pageable pageable);
}
