package br.pucminas.matriculas.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DisciplinaTest {

    @Test
    @DisplayName("Disciplina encerra as inscrições ao atingir 60 alunos")
    void encerraInscricoesAoAtingirLimite() {
        Disciplina disciplina = new Disciplina();

        disciplina.atualizarInscritos(59);
        assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.ABERTA);
        assertThat(disciplina.aceitaInscricoes()).isTrue();

        disciplina.atualizarInscritos(60);
        assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.ENCERRADA);
        assertThat(disciplina.aceitaInscricoes()).isFalse();
        assertThat(disciplina.getVagasDisponiveis()).isZero();
    }

    @Test
    @DisplayName("Disciplina lotada volta a aceitar inscrições quando uma vaga é liberada")
    void reabreQuandoVagaELiberada() {
        Disciplina disciplina = new Disciplina();
        disciplina.atualizarInscritos(60);

        disciplina.atualizarInscritos(59);

        assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.ABERTA);
        assertThat(disciplina.getVagasDisponiveis()).isEqualTo(1);
    }

    @Test
    @DisplayName("No encerramento do período, disciplina com menos de 3 alunos é cancelada")
    void cancelaComMenosDeTresAlunos() {
        Disciplina disciplina = new Disciplina();
        disciplina.atualizarInscritos(2);

        disciplina.encerrarPeriodo();

        assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.CANCELADA);
    }

    @Test
    @DisplayName("No encerramento do período, disciplina com 3 ou mais alunos fica ativa")
    void ativaComTresOuMaisAlunos() {
        Disciplina disciplina = new Disciplina();
        disciplina.atualizarInscritos(3);

        disciplina.encerrarPeriodo();

        assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.ATIVA);
    }

    @Test
    @DisplayName("Disciplina ativa ou cancelada não muda de status ao recalcular inscritos")
    void naoAlteraStatusDepoisDoEncerramento() {
        Disciplina disciplina = new Disciplina();
        disciplina.atualizarInscritos(1);
        disciplina.encerrarPeriodo();

        disciplina.atualizarInscritos(0);

        assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.CANCELADA);
        assertThat(disciplina.aceitaInscricoes()).isFalse();
    }
}
