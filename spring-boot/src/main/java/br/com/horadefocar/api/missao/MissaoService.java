package br.com.horadefocar.api.missao;

import br.com.horadefocar.api.missao.dto.AtualizarMissaoRequest;
import br.com.horadefocar.api.missao.dto.CriarMissaoRequest;
import br.com.horadefocar.api.missao.dto.MissaoResponse;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Regras de negócio e transações para operações de missão. */
@Service
@Transactional(readOnly = true)
public class MissaoService {
    private final MissaoRepository repository;

    public MissaoService(MissaoRepository repository) { this.repository = repository; }

    public List<MissaoResponse> listar() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream().map(MissaoResponse::from).toList();
    }

    public MissaoResponse buscar(Long id) { return MissaoResponse.from(obter(id)); }

    @Transactional
    public MissaoResponse criar(CriarMissaoRequest request) {
        return MissaoResponse.from(repository.save(new Missao(request.description().trim(), false)));
    }

    @Transactional
    public MissaoResponse atualizar(Long id, AtualizarMissaoRequest request) {
        Missao missao = obter(id);
        missao.setDescription(request.description().trim());
        missao.setCompleted(request.completed());
        return MissaoResponse.from(repository.save(missao));
    }

    @Transactional
    public void excluir(Long id) { repository.delete(obter(id)); }

    @Transactional
    public long excluirConcluidas() { return repository.deleteByCompletedTrue(); }

    @Transactional
    public void excluirTodas() { repository.deleteAllInBatch(); }

    private Missao obter(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Missão não encontrada."));
    }
}
