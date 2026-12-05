package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface AlunoRepository extends MongoRepository<Aluno, String> {

    Optional<Aluno> findByLogin(String login);

    boolean existsByLogin(String login);

    boolean existsByMatricula(String matricula);

    boolean existsByCurso(Curso curso);

    List<Aluno> findAllByOrderByNomeAsc();
}
