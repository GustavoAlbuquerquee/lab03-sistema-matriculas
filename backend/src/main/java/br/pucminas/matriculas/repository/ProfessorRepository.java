package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Professor;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface ProfessorRepository extends MongoRepository<Professor, String> {

    Optional<Professor> findByLogin(String login);

    boolean existsByLogin(String login);

    List<Professor> findAllByOrderByNomeAsc();
}
