package com.comandadigital.service;
import com.comandadigital.dto.prato.*;
import com.comandadigital.entity.*;
import com.comandadigital.enums.StatusPrato;
import com.comandadigital.exception.*;
import com.comandadigital.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @RequiredArgsConstructor
public class PratoService {
    private final PratoRepository pratoRepository;
    private final FichaTecnicaRepository fichaTecnicaRepository;
    private final CategoriaService categoriaService;
    @Transactional
    public PratoResponse criar(PratoRequest r) {
        Categoria cat = categoriaService.buscarEntidade(r.categoriaId());
        Prato p = Prato.builder().nome(r.nome()).descricao(r.descricao()).fotoUrl(r.fotoUrl()).precoVenda(r.precoVenda()).tempoPreparoMin(r.tempoPreparoMin()).categoria(cat).status(StatusPrato.INATIVO).build();
        return PratoResponse.from(pratoRepository.save(p));
    }
    public List<PratoResponse> listarCardapio() { return pratoRepository.findAllAtivosComFichaTecnica().stream().map(PratoResponse::from).toList(); }
    public Page<PratoResponse> listarTodos(StatusPrato s, Pageable p) {
        if(s!=null) return pratoRepository.findAllByStatus(s,p).map(PratoResponse::from);
        return pratoRepository.findAll(p).map(PratoResponse::from);
    }
    public PratoResponse buscarPorId(Long id) { return PratoResponse.from(buscarEntidade(id)); }
    @Transactional
    public PratoResponse atualizar(Long id, PratoRequest r) {
        Prato p = buscarEntidade(id); Categoria cat = categoriaService.buscarEntidade(r.categoriaId());
        p.setNome(r.nome()); p.setDescricao(r.descricao()); p.setFotoUrl(r.fotoUrl()); p.setPrecoVenda(r.precoVenda()); p.setTempoPreparoMin(r.tempoPreparoMin()); p.setCategoria(cat);
        return PratoResponse.from(p);
    }
    @Transactional
    public PratoResponse alterarStatus(Long id, StatusPrato s) {
        Prato p = buscarEntidade(id);
        if(s==StatusPrato.ATIVO && !fichaTecnicaRepository.existsByPratoId(id)) throw new RegraNegocioException("Prato '"+p.getNome()+"' não pode ser ativado sem ficha técnica.");
        p.setStatus(s); return PratoResponse.from(p);
    }
    @Transactional public void inativar(Long id) { buscarEntidade(id).setStatus(StatusPrato.INATIVO); }
    public Prato buscarEntidade(Long id) { return pratoRepository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Prato",id)); }
}
