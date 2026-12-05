package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.PeriodoMatricula;

import java.util.List;

public record EncerramentoResponse(
        PeriodoMatricula periodo,
        List<Disciplina> disciplinasAtivas,
        List<Disciplina> disciplinasCanceladas,
        int matriculasCanceladas,
        int cobrancasAtualizadas) {
}
