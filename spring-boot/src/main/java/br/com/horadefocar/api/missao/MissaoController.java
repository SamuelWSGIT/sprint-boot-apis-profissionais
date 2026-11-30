package br.com.horadefocar.api.missao;

import br.com.horadefocar.api.missao.dto.AtualizarMissaoRequest;
import br.com.horadefocar.api.missao.dto.CriarMissaoRequest;
import br.com.horadefocar.api.missao.dto.MissaoResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Endpoints REST consumidos pelo quadro de missões do HoraDeFocar. */
@RestController
@RequestMapping("/api/missoes")
@Tag(name = "Missões", description = "Cadastro e gerenciamento das missões de foco")
public class MissaoController {
    private final MissaoService service;

    public MissaoController(MissaoService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "Lista todas as missões")
    public List<MissaoResponse> listar() { return service.listar(); }

    @GetMapping("/{id}")
    @Operation(summary = "Busca uma missão pelo ID")
    public MissaoResponse buscar(@PathVariable Long id) { return service.buscar(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria uma missão pendente")
    public MissaoResponse criar(@Valid @RequestBody CriarMissaoRequest request) { return service.criar(request); }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza descrição e estado da missão")
    public MissaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody AtualizarMissaoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui uma missão")
    public void excluir(@PathVariable Long id) { service.excluir(id); }

    @DeleteMapping("/concluidas")
    @Operation(summary = "Exclui todas as missões concluídas")
    public LimpezaResponse excluirConcluidas() { return new LimpezaResponse(service.excluirConcluidas()); }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui todas as missões")
    public void excluirTodas() { service.excluirTodas(); }

    /** Informa quantos registros uma limpeza em lote removeu. */
    public record LimpezaResponse(long removidas) { }
}
