package br.com.horadefocar.api.missao;

import br.com.horadefocar.api.missao.dto.AtualizarMissaoRequest;
import br.com.horadefocar.api.missao.dto.CriarMissaoRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Testes unitários das regras de criação, atualização e busca de missões. */
class MissaoServiceTest {
    private final MissaoRepository repository = mock(MissaoRepository.class);
    private final MissaoService service = new MissaoService(repository);

    @Test
    void criaMissaoPendenteComDescricaoNormalizada() {
        when(repository.save(any(Missao.class))).thenAnswer(call -> {
            Missao saved = call.getArgument(0);
            return saved;
        });

        var result = service.criar(new CriarMissaoRequest("  Estudar Java  "));

        assertEquals("Estudar Java", result.description());
        assertFalse(result.completed());
    }

    @Test
    void atualizaDescricaoEEstado() {
        Missao existing = new Missao("Antiga", false);
        when(repository.findById(7L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        var result = service.atualizar(7L, new AtualizarMissaoRequest("Nova", true));

        assertEquals("Nova", result.description());
        assertTrue(result.completed());
    }

    @Test
    void retorna404QuandoMissaoNaoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertEquals(404, assertThrows(ResponseStatusException.class, () -> service.buscar(99L)).getStatusCode().value());
    }

    @Test
    void excluiTodasAsMissoesEmLote() {
        service.excluirTodas();
        verify(repository).deleteAllInBatch();
    }
}
