package com.comandadigital.controller;
import com.comandadigital.dto.usuario.*; import com.comandadigital.service.UsuarioService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/usuarios") @RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarioService;
    @PostMapping @ResponseStatus(HttpStatus.CREATED) @PreAuthorize("hasRole('ADMIN')")
    public UsuarioResponse criar(@RequestBody @Valid UsuarioRequest r) { return usuarioService.criar(r); }
    @GetMapping @PreAuthorize("hasAnyRole('ADMIN','GERENTE')") public List<UsuarioResponse> listar() { return usuarioService.listarTodos(); }
    @GetMapping("/{id}") @PreAuthorize("hasAnyRole('ADMIN','GERENTE')") public UsuarioResponse buscar(@PathVariable Long id) { return usuarioService.buscarPorId(id); }
    @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public UsuarioResponse atualizar(@PathVariable Long id, @RequestBody @Valid UsuarioRequest r) { return usuarioService.atualizar(id,r); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) @PreAuthorize("hasRole('ADMIN')") public void inativar(@PathVariable Long id) { usuarioService.inativar(id); }
}
