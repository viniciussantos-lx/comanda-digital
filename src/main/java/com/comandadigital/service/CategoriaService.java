package com.comandadigital.service;
import com.comandadigital.dto.categoria.*;
import com.comandadigital.entity.Categoria;
import com.comandadigital.enums.StatusGeral;
import com.comandadigital.exception.*;
import com.comandadigital.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @RequiredArgsConstructor
public class CategoriaService {
    private final CategoriaRepository categoriaRepository;
    @Transactional
    public CategoriaResponse criar(CategoriaRequest r) {
        if (categoriaRepository.existsByNome(r.nome())) throw new RegraNegocioException("Categoria já existe: "+r.nome());
        Categoria c = Categoria.builder().nome(r.nome()).descricao(r.descricao()).ordem(r.ordem()!=null?r.ordem():0).status(StatusGeral.ATIVO).build();
        return CategoriaResponse.from(categoriaRepository.save(c));
    }
    public List<CategoriaResponse> listarAtivas() {
        return categoriaRepository.findAllByStatusOrderByOrdemAsc(StatusGeral.ATIVO).stream().map(CategoriaResponse::from).toList();
    }
    public Page<CategoriaResponse> listarTodas(Pageable p) {
        return categoriaRepository.findAll(p).map(CategoriaResponse::from);
    }
    public CategoriaResponse buscarPorId(Long id) { return CategoriaResponse.from(buscarEntidade(id)); }
    @Transactional
    public CategoriaResponse atualizar(Long id, CategoriaRequest r) {
        Categoria c = buscarEntidade(id);
        c.setNome(r.nome()); c.setDescricao(r.descricao()); if(r.ordem()!=null) c.setOrdem(r.ordem());
        return CategoriaResponse.from(c);
    }
    @Transactional public void inativar(Long id) { buscarEntidade(id).setStatus(StatusGeral.INATIVO); }
    public Categoria buscarEntidade(Long id) { return categoriaRepository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Categoria",id)); }
}
