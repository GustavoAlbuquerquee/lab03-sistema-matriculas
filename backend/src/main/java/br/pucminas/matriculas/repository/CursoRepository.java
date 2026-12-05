package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CursoRepository extends MongoRepository<Curso, String> {

    boolean existsByNome(String nome);

    List<Curso> findAllByOrderByNomeAsc();
}
