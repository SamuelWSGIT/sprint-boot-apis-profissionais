package br.com.horadefocar.api.missao.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Campos aceitos ao criar uma missão; novas missões começam pendentes. */
public record CriarMissaoRequest(
        @NotBlank(message = "A descrição é obrigatória.")
        @Size(max = 200, message = "A descrição deve ter no máximo 200 caracteres.")
        String description) { }
