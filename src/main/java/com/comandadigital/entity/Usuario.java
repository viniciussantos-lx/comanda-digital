package com.comandadigital.entity;

import com.comandadigital.enums.PerfilUsuario;
import com.comandadigital.enums.StatusUsuario;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Usuário do sistema. Implementa UserDetails para integração direta
 * com Spring Security — o filtro JWT injeta esta classe via
 * @AuthenticationPrincipal nos controllers.
 *
 * Campos usados em outros arquivos:
 *   getId()       — JwtService, AuthService, PedidoController, CompraController, EstoqueController
 *   getNome()     — JwtService, AuthService, UsuarioResponse
 *   getEmail()    — JwtService, AuthService, UsuarioResponse, UsuarioRepository
 *   getPerfil()   — JwtService, AuthService, PedidoService (isAdminOuGerente)
 *   getSenhaHash()— getPassword() para Spring Security
 *   getTelefone() — UsuarioResponse, PedidoResponse
 *   getEndereco() — UsuarioResponse
 *   getStatus()   — isAccountNonLocked(), UsuarioResponse
 */
@Entity
@Table(name = "usuario")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Usuario implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false, unique = true, length = 200)
    private String email;

    // Armazena o hash BCrypt — nunca a senha em texto puro
    @Column(name = "senha_hash", nullable = false)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PerfilUsuario perfil;

    @Column(length = 20)
    private String telefone;

    @Column(length = 300)
    private String endereco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusUsuario status;

    // Relacionamento bidirecional: um usuário pode ter muitos pedidos
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Pedido> pedidos;

    // ── Implementação UserDetails (Spring Security) ──────────────────────────

    /**
     * Retorna a authority no formato "ROLE_ADMIN", "ROLE_CLIENTE" etc.
     * O prefixo ROLE_ é exigido pelo Spring Security para @PreAuthorize("hasRole('ADMIN')").
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + perfil.name()));
    }

    /** Spring Security usa este método para validar a senha no login. */
    @Override
    public String getPassword() {
        return senhaHash;
    }

    /** Spring Security usa o e-mail como identificador único (username). */
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** Conta bloqueada quando status = INATIVO (exclusão lógica). */
    @Override
    public boolean isAccountNonLocked() {
        return status == StatusUsuario.ATIVO;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** Desabilita o usuário quando status = INATIVO. */
    @Override
    public boolean isEnabled() {
        return status == StatusUsuario.ATIVO;
    }
}
