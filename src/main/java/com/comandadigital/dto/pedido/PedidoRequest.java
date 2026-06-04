package com.comandadigital.dto.pedido;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record PedidoRequest(

    @NotBlank(message = "Endereço de entrega é obrigatório")
    @Size(max = 300)
    String enderecoEntrega,

    /**
     * Observação geral do pedido (ex: "apartamento 42, interfone quebrado").
     * Diferente das observações por item.
     */
    @Size(max = 500)
    String observacoes,

    @NotEmpty(message = "O pedido deve ter pelo menos um item")
    @Valid
    List<PedidoItemRequest> itens
) {}
