package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;

import java.util.List;

public record InscricaoResponse(
        PeriodoMatricula periodo,
        List<Matricula> matriculas,
        long obrigatorias,
        long optativas,
        int limiteObrigatorias,
        int limiteOptativas,
        Cobranca cobranca,
        boolean confirmada) {
}
