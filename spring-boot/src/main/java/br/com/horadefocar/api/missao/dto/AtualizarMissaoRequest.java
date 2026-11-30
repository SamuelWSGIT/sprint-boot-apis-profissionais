package br.com.horadefocar.api.missao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Representação completa recebida no PUT, compatível com o modelo do front-end. */
public record AtualizarMissaoRequest(
        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 200, message = "A descrição deve ter no máximo 200 caracteres.")
        String description,
        boolean completed) { }
