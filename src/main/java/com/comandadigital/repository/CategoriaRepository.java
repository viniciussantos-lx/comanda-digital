package com.comandadigital.repository;
import com.comandadigital.entity.Categoria;
import com.comandadigital.enums.StatusGeral;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    List<Categoria> findAllByStatusOrderByOrdemAsc(StatusGeral status);
    Page<Categoria> findAll(Pageable pageable);
    boolean existsByNome(String nome);
}
