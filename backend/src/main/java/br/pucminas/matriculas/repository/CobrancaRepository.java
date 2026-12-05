package br.pucminas.matriculas.repository;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.StatusCobranca;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CobrancaRepository extends MongoRepository<Cobranca, String> {

    List<Cobranca> findAllByOrderByDataGeracaoDesc();

    List<Cobranca> findBySemestreAndStatus(String semestre, StatusCobranca status);

    List<Cobranca> findByAlunoAndSemestreAndStatus(Aluno aluno, String semestre, StatusCobranca status);
}
