package com.comandadigital.dto.usuario;
import com.comandadigital.enums.PerfilUsuario;
import jakarta.validation.constraints.*;
public record UsuarioRequest(
    @NotBlank @Size(min=2,max=150) String nome,
    @NotBlank @Email String email,
    @NotBlank @Size(min=6) String senha,
    @Size(max=20) String telefone,
    @Size(max=300) String endereco,
    PerfilUsuario perfil
) {}
