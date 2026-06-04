package com.comandadigital.dto.auth;
public record LoginResponse(String token, String tipo, String nome, String perfil, Long usuarioId) {}
