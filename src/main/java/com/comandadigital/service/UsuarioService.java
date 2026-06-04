package com.comandadigital.service;

import com.comandadigital.dto.usuario.UsuarioRequest;
import com.comandadigital.dto.usuario.UsuarioResponse;
import com.comandadigital.entity.Usuario;
import com.comandadigital.enums.PerfilUsuario;
import com.comandadigital.enums.StatusUsuario;
import com.comandadigital.exception.EmailJaCadastradoException;
import com.comandadigital.exception.RecursoNaoEncontradoException;
import com.comandadigital.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder   passwordEncoder;

    /** ADMIN cria qualquer perfil */
    @Transactional
    public UsuarioResponse criar(UsuarioRequest request) {
        // RN-10: e-mail único → HTTP 409 Conflict
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException(request.email());
        }

        PerfilUsuario perfil = request.perfil() != null
            ? request.perfil()
            : PerfilUsuario.CLIENTE;

        Usuario usuario = Usuario.builder()
            .nome(request.nome())
            .email(request.email())
            .senhaHash(passwordEncoder.encode(request.senha()))
            .perfil(perfil)
            .telefone(request.telefone())
            .endereco(request.endereco())
            .status(StatusUsuario.ATIVO)
            .build();

        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public List<UsuarioResponse> listarTodos() {
        return usuarioRepository.findAll().stream()
            .map(UsuarioResponse::from)
            .toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        return UsuarioResponse.from(buscarEntidade(id));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioRequest request) {
        Usuario usuario = buscarEntidade(id);

        // Verifica conflito apenas se o e-mail mudou
        if (!usuario.getEmail().equalsIgnoreCase(request.email())
                && usuarioRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException(request.email());
        }

        usuario.setNome(request.nome());
        usuario.setEmail(request.email());
        usuario.setTelefone(request.telefone());
        usuario.setEndereco(request.endereco());

        if (request.senha() != null && !request.senha().isBlank()) {
            usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
        }

        return UsuarioResponse.from(usuario);
    }

    @Transactional
    public void inativar(Long id) {
        buscarEntidade(id).setStatus(StatusUsuario.INATIVO);
    }

    public Usuario buscarEntidade(Long id) {
        return usuarioRepository.findById(id)
            .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário", id));
    }
}
