package com.comandadigital.service;
import com.comandadigital.dto.ingrediente.*;
import com.comandadigital.entity.Ingrediente;
import com.comandadigital.enums.StatusGeral;
import com.comandadigital.exception.RecursoNaoEncontradoException;
import com.comandadigital.repository.IngredienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
@Service @RequiredArgsConstructor
public class IngredienteService {
    private final IngredienteRepository ingredienteRepository;
    @Transactional
    public IngredienteResponse criar(IngredienteRequest r) {
        Ingrediente i = Ingrediente.builder().nome(r.nome()).sku(r.sku()).unidadeMedida(r.unidadeMedida().toUpperCase()).custoUnitario(r.custoUnitario()).estoqueMinimo(r.estoqueMinimo()!=null?r.estoqueMinimo():BigDecimal.ZERO).status(StatusGeral.ATIVO).build();
        return IngredienteResponse.from(ingredienteRepository.save(i));
    }
    public Page<IngredienteResponse> listarAtivos(Pageable p) { return ingredienteRepository.findAllByStatus(StatusGeral.ATIVO,p).map(IngredienteResponse::from); }
    public IngredienteResponse buscarPorId(Long id) { return IngredienteResponse.from(buscarEntidade(id)); }
    public BigDecimal buscarSaldoEstoque(Long id) { return ingredienteRepository.calcularSaldoEstoque(id); }
    @Transactional
    public IngredienteResponse atualizar(Long id, IngredienteRequest r) {
        Ingrediente i = buscarEntidade(id); i.setNome(r.nome()); i.setUnidadeMedida(r.unidadeMedida().toUpperCase()); i.setCustoUnitario(r.custoUnitario()); if(r.estoqueMinimo()!=null) i.setEstoqueMinimo(r.estoqueMinimo()); if(r.sku()!=null) i.setSku(r.sku());
        return IngredienteResponse.from(i);
    }
    @Transactional public void inativar(Long id) { buscarEntidade(id).setStatus(StatusGeral.INATIVO); }
    public Ingrediente buscarEntidade(Long id) { return ingredienteRepository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Ingrediente",id)); }
}
