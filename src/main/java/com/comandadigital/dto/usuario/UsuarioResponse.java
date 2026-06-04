package com.comandadigital.dto.usuario;
import com.comandadigital.entity.Usuario;
import com.comandadigital.enums.PerfilUsuario;
import com.comandadigital.enums.StatusUsuario;
public record UsuarioResponse(Long id, String nome, String email, String telefone, String endereco, PerfilUsuario perfil, StatusUsuario status) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getNome(), u.getEmail(), u.getTelefone(), u.getEndereco(), u.getPerfil(), u.getStatus());
    }
}
