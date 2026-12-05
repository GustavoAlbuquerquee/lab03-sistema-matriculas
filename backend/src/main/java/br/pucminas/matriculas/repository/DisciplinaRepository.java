package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Professor;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    List<Disciplina> findAllByOrderBySemestreDescCodigoAsc();

    List<Disciplina> findBySemestre(String semestre);

    List<Disciplina> findByCursoOrderBySemestreDescCodigoAsc(Curso curso);

    List<Disciplina> findByCursoAndSemestreOrderByCodigoAsc(Curso curso, String semestre);

    List<Disciplina> findByProfessorOrderBySemestreDescCodigoAsc(Professor professor);

    boolean existsByCurso(Curso curso);

    boolean existsByProfessor(Professor professor);

    boolean existsByCodigoAndSemestre(String codigo, String semestre);
}
