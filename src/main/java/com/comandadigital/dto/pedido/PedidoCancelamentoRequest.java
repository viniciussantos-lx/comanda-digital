package com.comandadigital.dto.pedido;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body do endpoint PATCH /api/admin/pedidos/{id}/cancelar (RF-018).
 * O motivo é obrigatório para rastreabilidade.
 */
public record PedidoCancelamentoRequest(

    @NotBlank(message = "Motivo do cancelamento é obrigatório")
    @Size(min = 5, max = 500, message = "Motivo deve ter entre 5 e 500 caracteres")
    String motivo
) {}
