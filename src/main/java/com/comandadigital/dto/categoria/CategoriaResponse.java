package com.comandadigital.dto.categoria;
import com.comandadigital.entity.Categoria;
import com.comandadigital.enums.StatusGeral;
public record CategoriaResponse(Long id, String nome, String descricao, Integer ordem, StatusGeral status) {
    public static CategoriaResponse from(Categoria c) {
        return new CategoriaResponse(c.getId(), c.getNome(), c.getDescricao(), c.getOrdem(), c.getStatus());
    }
}
