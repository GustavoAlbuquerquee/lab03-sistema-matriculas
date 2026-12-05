package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Secretaria;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface SecretariaRepository extends MongoRepository<Secretaria, String> {

    Optional<Secretaria> findByLogin(String login);

    boolean existsByLogin(String login);
}
