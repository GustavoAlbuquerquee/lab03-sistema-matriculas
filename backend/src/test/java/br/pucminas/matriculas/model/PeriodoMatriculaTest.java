package br.pucminas.matriculas.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PeriodoMatriculaTest {

    private final LocalDate hoje = LocalDate.now();

    @Test
    @DisplayName("Período aberto permite matrícula apenas entre as datas de início e término")
    void permiteMatriculaDentroDasDatas() {
        PeriodoMatricula periodo = new PeriodoMatricula("2027/1", hoje, hoje.plusDays(10));

        assertThat(periodo.permiteMatricula(hoje)).isTrue();
        assertThat(periodo.permiteMatricula(hoje.plusDays(10))).isTrue();
        assertThat(periodo.permiteMatricula(hoje.minusDays(1))).isFalse();
        assertThat(periodo.permiteMatricula(hoje.plusDays(11))).isFalse();
    }

    @Test
    @DisplayName("Período encerrado não permite matrícula")
    void encerradoNaoPermiteMatricula() {
        PeriodoMatricula periodo = new PeriodoMatricula("2027/1", hoje, hoje.plusDays(10));

        periodo.encerrar();

        assertThat(periodo.isAberto()).isFalse();
        assertThat(periodo.getDataEncerramento()).isNotNull();
        assertThat(periodo.permiteMatricula(hoje)).isFalse();
    }
}
