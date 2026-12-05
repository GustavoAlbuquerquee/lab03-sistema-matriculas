package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusMatricula;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoOrderByDataMatriculaDesc(Aluno aluno);

    List<Matricula> findByAlunoAndSemestreOrderByDataMatriculaAsc(Aluno aluno, String semestre);

    List<Matricula> findByAlunoAndSemestreAndStatus(Aluno aluno, String semestre, StatusMatricula status);

    List<Matricula> findByDisciplinaAndStatus(Disciplina disciplina, StatusMatricula status);

    List<Matricula> findByDisciplinaAndStatusNot(Disciplina disciplina, StatusMatricula status);

    long countByDisciplinaAndStatus(Disciplina disciplina, StatusMatricula status);

    boolean existsByDisciplina(Disciplina disciplina);

    boolean existsByAluno(Aluno aluno);
}
