package com.comandadigital.service;

import com.comandadigital.config.JwtService;
import com.comandadigital.dto.auth.LoginRequest;
import com.comandadigital.dto.auth.LoginResponse;
import com.comandadigital.dto.usuario.UsuarioRequest;
import com.comandadigital.dto.usuario.UsuarioResponse;
import com.comandadigital.entity.Usuario;
import com.comandadigital.enums.PerfilUsuario;
import com.comandadigital.enums.StatusUsuario;
import com.comandadigital.exception.EmailJaCadastradoException;
import com.comandadigital.exception.RegraNegocioException;
import com.comandadigital.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository      usuarioRepository;
    private final PasswordEncoder        passwordEncoder;
    private final JwtService             jwtService;
    private final AuthenticationManager  authenticationManager;

    /**
     * Registro público: cria apenas CLIENTE.
     * RN-10: e-mail duplicado → 409 Conflict.
     */
    @Transactional
    public UsuarioResponse registrar(UsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new EmailJaCadastradoException(request.email());
        }

        Usuario usuario = Usuario.builder()
            .nome(request.nome())
            .email(request.email())
            .senhaHash(passwordEncoder.encode(request.senha()))
            .perfil(PerfilUsuario.CLIENTE)
            .telefone(request.telefone())
            .endereco(request.endereco())
            .status(StatusUsuario.ATIVO)
            .build();

        return UsuarioResponse.from(usuarioRepository.save(usuario));
    }

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.senha())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.email())
            .orElseThrow(() -> new RegraNegocioException("Usuário não encontrado"));

        String token = jwtService.gerarToken(usuario);

        return new LoginResponse(
            token,
            "Bearer",
            usuario.getNome(),
            usuario.getPerfil().name(),
            usuario.getId()
        );
    }
}
