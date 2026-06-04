package com.comandadigital.repository;

import com.comandadigital.entity.FichaTecnica;
import com.comandadigital.enums.StatusPrato;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FichaTecnicaRepository extends JpaRepository<FichaTecnica, Long> {

    Optional<FichaTecnica> findByPratoId(Long pratoId);

    boolean existsByPratoId(Long pratoId);

    @Query("""
        SELECT ft FROM FichaTecnica ft
        JOIN FETCH ft.itens i
        JOIN FETCH i.ingrediente
        WHERE ft.prato.id = :pratoId
    """)
    Optional<FichaTecnica> findByPratoIdComItens(@Param("pratoId") Long pratoId);

    /** Para calcular food cost médio no dashboard (RF-034) */
    @Query("SELECT ft FROM FichaTecnica ft WHERE ft.prato.status = :status")
    List<FichaTecnica> findAllByPratoStatus(@Param("status") StatusPrato status);
}
