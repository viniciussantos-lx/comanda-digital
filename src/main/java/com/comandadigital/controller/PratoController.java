package com.comandadigital.controller;

import com.comandadigital.dto.fichaTecnica.FichaTecnicaResponse;
import com.comandadigital.dto.prato.PratoRequest;
import com.comandadigital.dto.prato.PratoResponse;
import com.comandadigital.enums.StatusPrato;
import com.comandadigital.service.FichaTecnicaService;
import com.comandadigital.service.PratoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PratoController {

    private final PratoService        pratoService;
    private final FichaTecnicaService fichaTecnicaService;

    // ── Cardápio público ────────────────────────────────────────────────────

    /**
     * GET /api/cardapio
     * Público — sem autenticação.
     * Retorna apenas pratos ATIVOS com ficha técnica, por categoria ordenada.
     */
    @GetMapping("/api/cardapio")
    public List<PratoResponse> cardapio() {
        return pratoService.listarCardapio();
    }

    /**
     * GET /api/cardapio/{id}
     * Público — detalhe de um prato específico (RF-002).
     */
    @GetMapping("/api/cardapio/{id}")
    public PratoResponse detalharCardapio(@PathVariable Long id) {
        return pratoService.buscarPorId(id);
    }

    // ── CRUD admin ──────────────────────────────────────────────────────────

    @PostMapping("/api/admin/pratos")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public PratoResponse criar(@RequestBody @Valid PratoRequest request) {
        return pratoService.criar(request);
    }

    /**
     * GET /api/admin/pratos
     * Lista todos os pratos com paginação e filtro opcional de status (RNF-08).
     * ?status=ATIVO&page=0&size=20
     */
    @GetMapping("/api/admin/pratos")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE','COZINHEIRO')")
    public Page<PratoResponse> listarTodos(
            @RequestParam(required = false) StatusPrato status,
            @PageableDefault(size = 20, sort = "nome",
                direction = Sort.Direction.ASC) Pageable pageable) {
        return pratoService.listarTodos(status, pageable);
    }

    @GetMapping("/api/admin/pratos/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE','COZINHEIRO')")
    public PratoResponse buscarPorId(@PathVariable Long id) {
        return pratoService.buscarPorId(id);
    }

    @PutMapping("/api/admin/pratos/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public PratoResponse atualizar(
            @PathVariable Long id,
            @RequestBody @Valid PratoRequest request) {
        return pratoService.atualizar(id, request);
    }

    @PatchMapping("/api/admin/pratos/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public PratoResponse alterarStatus(
            @PathVariable Long id,
            @RequestParam StatusPrato status) {
        return pratoService.alterarStatus(id, status);
    }

    @DeleteMapping("/api/admin/pratos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public void inativar(@PathVariable Long id) {
        pratoService.inativar(id);
    }

    /**
     * GET /api/admin/pratos/{id}/custo
     * Retorna custo calculado e food cost% separado do CRUD (SRS seção 7).
     * Permite consulta rápida sem trazer todos os dados do prato.
     */
    @GetMapping("/api/admin/pratos/{id}/custo")
    @PreAuthorize("hasAnyRole('ADMIN','GERENTE')")
    public FichaTecnicaResponse custo(@PathVariable Long id) {
        return fichaTecnicaService.buscarPorPrato(id);
    }
}
