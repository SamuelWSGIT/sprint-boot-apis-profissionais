package br.com.horadefocar.api.missao;

import org.springframework.data.jpa.repository.JpaRepository;

/** Acesso persistente às missões e consultas usadas pela lista do front-end. */
public interface MissaoRepository extends JpaRepository<Missao, Long> {
    long deleteByCompletedTrue();
}
