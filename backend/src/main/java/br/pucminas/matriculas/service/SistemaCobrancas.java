package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Matricula;

import java.util.List;
import java.util.Optional;

public interface SistemaCobrancas {

    Optional<Cobranca> notificarInscricao(Aluno aluno, String semestre, List<Matricula> matriculas);

    Optional<Cobranca> buscarVigente(Aluno aluno, String semestre);

    List<Cobranca> listarVigentes(String semestre);

    List<Cobranca> listar();
}
