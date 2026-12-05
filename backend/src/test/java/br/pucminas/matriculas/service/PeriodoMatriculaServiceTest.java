package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static br.pucminas.matriculas.TestData.SEMESTRE;
import static br.pucminas.matriculas.TestData.aluno;
import static br.pucminas.matriculas.TestData.curso;
import static br.pucminas.matriculas.TestData.disciplina;
import static br.pucminas.matriculas.TestData.matricula;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PeriodoMatriculaServiceTest {

    @Mock
    private PeriodoMatriculaRepository periodoRepository;

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @Mock
    private MatriculaRepository matriculaRepository;

    @Mock
    private SistemaCobrancas sistemaCobrancas;

    private PeriodoMatriculaService service;
    private final LocalDate hoje = LocalDate.now();

    @BeforeEach
    void setUp() {
        service = new PeriodoMatriculaService(periodoRepository, disciplinaRepository, matriculaRepository, sistemaCobrancas);
        when(periodoRepository.save(any(PeriodoMatricula.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    @DisplayName("Abre um período de matrícula para um novo semestre")
    void abrePeriodo() {
        when(periodoRepository.findFirstByAbertoTrue()).thenReturn(Optional.empty());

        PeriodoMatricula periodo = service.abrir(new PeriodoRequest(SEMESTRE, hoje, hoje.plusDays(15)));

        assertThat(periodo.isAberto()).isTrue();
        assertThat(periodo.getSemestre()).isEqualTo(SEMESTRE);
    }

    @Test
    @DisplayName("Bloqueia abertura quando já existe outro período aberto")
    void bloqueiaSegundoPeriodoAberto() {
        PeriodoMatricula aberto = new PeriodoMatricula("2026/2", hoje.minusDays(5), hoje.plusDays(5));
        when(periodoRepository.findFirstByAbertoTrue()).thenReturn(Optional.of(aberto));

        assertThatThrownBy(() -> service.abrir(new PeriodoRequest(SEMESTRE, hoje, hoje.plusDays(15))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Já existe um período de matrícula aberto (2026/2)");
    }

    @Test
    @DisplayName("Bloqueia período com término antes do início")
    void bloqueiaDatasInvertidas() {
        assertThatThrownBy(() -> service.abrir(new PeriodoRequest(SEMESTRE, hoje.plusDays(10), hoje.plusDays(2))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("A data de término deve ser igual ou posterior à data de início");
    }

    @Test
    @DisplayName("Bloqueia segundo período para o mesmo semestre")
    void bloqueiaSemestreRepetido() {
        when(periodoRepository.findFirstByAbertoTrue()).thenReturn(Optional.empty());
        when(periodoRepository.existsBySemestre(SEMESTRE)).thenReturn(true);

        assertThatThrownBy(() -> service.abrir(new PeriodoRequest(SEMESTRE, hoje, hoje.plusDays(15))))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Já existe um período de matrícula para o semestre " + SEMESTRE);
    }

    @Test
    @DisplayName("Encerramento cancela disciplinas com menos de 3 alunos e ativa as demais")
    void encerraPeriodoAplicandoMinimoDeAlunos() {
        Curso curso = curso("c1");
        PeriodoMatricula periodo = periodoAberto();
        Disciplina poucosAlunos = disciplina("es102", curso, 4);
        Disciplina suficientes = disciplina("es101", curso, 4);
        List<Matricula> doisAlunos = List.of(
                matricula("m1", aluno("a1", curso), poucosAlunos, TipoMatricula.OBRIGATORIA),
                matricula("m2", aluno("a2", curso), poucosAlunos, TipoMatricula.OBRIGATORIA));
        List<Matricula> tresAlunos = List.of(
                matricula("m3", aluno("a1", curso), suficientes, TipoMatricula.OBRIGATORIA),
                matricula("m4", aluno("a2", curso), suficientes, TipoMatricula.OBRIGATORIA),
                matricula("m5", aluno("a3", curso), suficientes, TipoMatricula.OPTATIVA));
        when(disciplinaRepository.findBySemestre(SEMESTRE)).thenReturn(List.of(poucosAlunos, suficientes));
        when(matriculaRepository.findByDisciplinaAndStatus(poucosAlunos, StatusMatricula.ATIVA)).thenReturn(doisAlunos);
        when(matriculaRepository.findByDisciplinaAndStatus(suficientes, StatusMatricula.ATIVA)).thenReturn(tresAlunos);
        when(sistemaCobrancas.listarVigentes(SEMESTRE)).thenReturn(List.of());

        EncerramentoResponse resultado = service.encerrar("p1");

        assertThat(poucosAlunos.getStatus()).isEqualTo(StatusDisciplina.CANCELADA);
        assertThat(suficientes.getStatus()).isEqualTo(StatusDisciplina.ATIVA);
        assertThat(doisAlunos).allMatch(m -> m.getStatus() == StatusMatricula.DISCIPLINA_CANCELADA);
        assertThat(tresAlunos).allMatch(Matricula::isAtiva);
        assertThat(periodo.isAberto()).isFalse();
        assertThat(resultado.disciplinasCanceladas()).containsExactly(poucosAlunos);
        assertThat(resultado.disciplinasAtivas()).containsExactly(suficientes);
        assertThat(resultado.matriculasCanceladas()).isEqualTo(2);
    }

    @Test
    @DisplayName("Encerramento notifica o sistema de cobranças quando uma disciplina cobrada é cancelada")
    void encerramentoAtualizaCobrancas() {
        Curso curso = curso("c1");
        periodoAberto();
        Aluno aluno = aluno("a1", curso);
        Disciplina cancelada = disciplina("es102", curso, 4);
        Disciplina ativa = disciplina("es101", curso, 4);
        Matricula naCancelada = matricula("m1", aluno, cancelada, TipoMatricula.OBRIGATORIA);
        Matricula naAtiva = matricula("m2", aluno, ativa, TipoMatricula.OBRIGATORIA);
        Cobranca vigente = new Cobranca(aluno, SEMESTRE);
        vigente.adicionarItem(cancelada, new BigDecimal("150.00"));
        vigente.adicionarItem(ativa, new BigDecimal("150.00"));
        when(disciplinaRepository.findBySemestre(SEMESTRE)).thenReturn(List.of(cancelada));
        when(matriculaRepository.findByDisciplinaAndStatus(cancelada, StatusMatricula.ATIVA)).thenReturn(List.of(naCancelada));
        when(sistemaCobrancas.listarVigentes(SEMESTRE)).thenReturn(List.of(vigente));
        when(matriculaRepository.findByAlunoAndSemestreAndStatus(aluno, SEMESTRE, StatusMatricula.ATIVA)).thenReturn(List.of(naAtiva));

        EncerramentoResponse resultado = service.encerrar("p1");

        assertThat(resultado.cobrancasAtualizadas()).isEqualTo(1);
        verify(sistemaCobrancas).notificarInscricao(aluno, SEMESTRE, List.of(naAtiva));
    }

    @Test
    @DisplayName("Encerramento não gera nova cobrança quando as matrículas cobradas continuam válidas")
    void encerramentoMantemCobrancaCorreta() {
        Curso curso = curso("c1");
        periodoAberto();
        Aluno aluno = aluno("a1", curso);
        Disciplina ativa = disciplina("es101", curso, 4);
        Matricula naAtiva = matricula("m2", aluno, ativa, TipoMatricula.OBRIGATORIA);
        Cobranca vigente = new Cobranca(aluno, SEMESTRE);
        vigente.adicionarItem(ativa, new BigDecimal("150.00"));
        when(disciplinaRepository.findBySemestre(SEMESTRE)).thenReturn(List.of());
        when(sistemaCobrancas.listarVigentes(SEMESTRE)).thenReturn(List.of(vigente));
        when(matriculaRepository.findByAlunoAndSemestreAndStatus(aluno, SEMESTRE, StatusMatricula.ATIVA)).thenReturn(List.of(naAtiva));

        EncerramentoResponse resultado = service.encerrar("p1");

        assertThat(resultado.cobrancasAtualizadas()).isZero();
        verify(sistemaCobrancas, never()).notificarInscricao(any(), any(), anyList());
    }

    @Test
    @DisplayName("Bloqueia encerramento de período já encerrado")
    void bloqueiaEncerramentoRepetido() {
        PeriodoMatricula periodo = periodoAberto();
        periodo.encerrar();

        assertThatThrownBy(() -> service.encerrar("p1"))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage("Este período de matrícula já foi encerrado");
    }

    private PeriodoMatricula periodoAberto() {
        PeriodoMatricula periodo = new PeriodoMatricula(SEMESTRE, hoje.minusDays(10), hoje.plusDays(5));
        periodo.setId("p1");
        when(periodoRepository.findById("p1")).thenReturn(Optional.of(periodo));
        return periodo;
    }
}
