package com.comandadigital.service;
import com.comandadigital.dto.fornecedor.*;
import com.comandadigital.entity.Fornecedor;
import com.comandadigital.enums.StatusGeral;
import com.comandadigital.exception.*;
import com.comandadigital.repository.FornecedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class FornecedorService {
    private final FornecedorRepository fornecedorRepository;
    @Transactional
    public FornecedorResponse criar(FornecedorRequest r) {
        if(r.cnpj()!=null && fornecedorRepository.existsByCnpj(r.cnpj())) throw new RegraNegocioException("CNPJ já cadastrado: "+r.cnpj());
        Fornecedor f = Fornecedor.builder().razaoSocial(r.razaoSocial()).cnpj(r.cnpj()).telefone(r.telefone()).email(r.email()).status(StatusGeral.ATIVO).build();
        return FornecedorResponse.from(fornecedorRepository.save(f));
    }
    public Page<FornecedorResponse> listarAtivos(Pageable p) { return fornecedorRepository.findAllByStatus(StatusGeral.ATIVO,p).map(FornecedorResponse::from); }
    public FornecedorResponse buscarPorId(Long id) { return FornecedorResponse.from(buscarEntidade(id)); }
    @Transactional
    public FornecedorResponse atualizar(Long id, FornecedorRequest r) {
        Fornecedor f = buscarEntidade(id);
        if(r.cnpj()!=null && !r.cnpj().equals(f.getCnpj()) && fornecedorRepository.existsByCnpj(r.cnpj())) throw new RegraNegocioException("CNPJ já em uso: "+r.cnpj());
        f.setRazaoSocial(r.razaoSocial()); f.setCnpj(r.cnpj()); f.setTelefone(r.telefone()); f.setEmail(r.email());
        return FornecedorResponse.from(f);
    }
    @Transactional public void inativar(Long id) { buscarEntidade(id).setStatus(StatusGeral.INATIVO); }
    public Fornecedor buscarEntidade(Long id) { return fornecedorRepository.findById(id).orElseThrow(()->new RecursoNaoEncontradoException("Fornecedor",id)); }
}
