package br.com.horadefocar.api.missao.dto;

import br.com.horadefocar.api.missao.Missao;

/** Resposta pública sem expor diretamente a entidade JPA. */
public record MissaoResponse(Long id, String description, boolean completed) {
    public static MissaoResponse from(Missao missao) {
        return new MissaoResponse(missao.getId(), missao.getDescription(), missao.isCompleted());
    }
}
