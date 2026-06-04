package com.comandadigital.service;

import com.comandadigital.dto.fornecedorProduto.FornecedorProdutoRequest;
import com.comandadigital.dto.fornecedorProduto.FornecedorProdutoResponse;
import com.comandadigital.entity.FornecedorProduto;
import com.comandadigital.entity.Ingrediente;
import com.comandadigital.entity.Fornecedor;
import com.comandadigital.exception.RecursoNaoEncontradoException;
import com.comandadigital.exception.RegraNegocioException;
import com.comandadigital.repository.FornecedorProdutoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FornecedorProdutoService {

    private final FornecedorProdutoRepository fornecedorProdutoRepository;
    private final FornecedorService           fornecedorService;
    private final IngredienteService          ingredienteService;

    /**
     * Vincula um ingrediente a um fornecedor com preço (RF-022).
     * Garante que não haja duplicata (mesmo fornecedor + ingrediente).
     */
    @Transactional
    public FornecedorProdutoResponse adicionar(
            Long fornecedorId, FornecedorProdutoRequest request) {

        Fornecedor  fornecedor  = fornecedorService.buscarEntidade(fornecedorId);
        Ingrediente ingrediente = ingredienteService.buscarEntidade(request.ingredienteId());

        if (fornecedorProdutoRepository.existsByFornecedorIdAndIngredienteId(
                fornecedorId, request.ingredienteId())) {
            throw new RegraNegocioException(
                "Fornecedor '" + fornecedor.getRazaoSocial()
                + "' já possui o ingrediente '" + ingrediente.getNome()
                + "' no catálogo. Use o endpoint de atualização."
            );
        }

        FornecedorProduto fp = FornecedorProduto.builder()
            .fornecedor(fornecedor)
            .ingrediente(ingrediente)
            .preco(request.preco())
            .unidadeVenda(request.unidadeVenda())
            .prazoEntregaDias(request.prazoEntregaDias())
            .preferencial(request.preferencial() != null ? request.preferencial() : false)
            .build();

        return FornecedorProdutoResponse.from(fornecedorProdutoRepository.save(fp));
    }

    @Transactional
    public FornecedorProdutoResponse atualizar(
            Long id, FornecedorProdutoRequest request) {

        FornecedorProduto fp = buscarEntidade(id);

        fp.setPreco(request.preco());
        fp.setUnidadeVenda(request.unidadeVenda());
        fp.setPrazoEntregaDias(request.prazoEntregaDias());

        if (request.preferencial() != null) {
            fp.setPreferencial(request.preferencial());
        }

        return FornecedorProdutoResponse.from(fp);
    }

    public List<FornecedorProdutoResponse> listarPorFornecedor(Long fornecedorId) {
        fornecedorService.buscarEntidade(fornecedorId);
        return fornecedorProdutoRepository.findAllByFornecedorId(fornecedorId).stream()
            .map(FornecedorProdutoResponse::from)
            .toList();
    }

    /**
     * Cotação comparativa: todos os fornecedores de um ingrediente
     * ordenados por preço crescente (RF-023).
     */
    public List<FornecedorProdutoResponse> cotacao(Long ingredienteId) {
        ingredienteService.buscarEntidade(ingredienteId);
        return fornecedorProdutoRepository
            .findCotacaoByIngredienteId(ingredienteId).stream()
            .map(FornecedorProdutoResponse::from)
            .toList();
    }

    @Transactional
    public void remover(Long id) {
        fornecedorProdutoRepository.delete(buscarEntidade(id));
    }

    public FornecedorProduto buscarEntidade(Long id) {
        return fornecedorProdutoRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Catálogo de fornecedor", id));
    }
}
