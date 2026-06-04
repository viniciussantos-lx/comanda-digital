package com.comandadigital.controller;
import com.comandadigital.dto.fichaTecnica.*; import com.comandadigital.service.FichaTecnicaService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/admin/fichas-tecnicas") @RequiredArgsConstructor @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
public class FichaTecnicaController {
    private final FichaTecnicaService fichaTecnicaService;
    @PostMapping @ResponseStatus(HttpStatus.CREATED) public FichaTecnicaResponse salvar(@RequestBody @Valid FichaTecnicaRequest r) { return fichaTecnicaService.salvar(r); }
    @PutMapping("/prato/{pratoId}") public FichaTecnicaResponse atualizar(@PathVariable Long pratoId, @RequestBody @Valid FichaTecnicaRequest r) { return fichaTecnicaService.atualizar(pratoId,r); }
    @GetMapping("/prato/{pratoId}") public FichaTecnicaResponse buscar(@PathVariable Long pratoId) { return fichaTecnicaService.buscarPorPrato(pratoId); }
}
