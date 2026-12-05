package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.exception.AcessoNegadoException;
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
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static br.pucminas.matriculas.TestData.SEMESTRE;
import static br.pucminas.matriculas.TestData.aluno;
import static br.pucminas.matriculas.TestData.curso;
import static br.pucminas.matriculas.TestData.disciplina;
import static br.pucminas.matriculas.TestData.matricula;
import static br.pucminas.matriculas.TestData.professor;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MatriculaServiceTest {

    @Mock
    private MatriculaRepository matriculaRepository;

    @Mock
    private DisciplinaRepository disciplinaRepository;

    @Mock
    private PeriodoMatriculaRepository periodoRepository;

    @Mock
    private SistemaCobrancas sistemaCobrancas;

    private MatriculaService service;
    private Curso curso;
    private Aluno aluno;
    private List<Matricula> ativasDoAluno;

    @BeforeEach
    void setUp() {
        PeriodoMatriculaService periodoService = new PeriodoMatriculaService(
                periodoRepository, disciplinaRepository, matriculaRepository, sistemaCobrancas);
        service = new MatriculaService(matriculaRepository, disciplinaRepository, periodoService, sistemaCobrancas);
        curso = curso("c1");
        aluno = aluno("a1", curso);
        ativasDoAluno = new ArrayList<>();
        PeriodoMatricula periodo = new PeriodoMatricula(SEMESTRE, LocalDate.now().minusDays(1), LocalDate.now().plusDays(10));
        when(periodoRepository.findFirstByAbertoTrue()).thenReturn(Optional.of(periodo));
        when(matriculaRepository.findByAlunoAndSemestreAndStatus(aluno, SEMESTRE, StatusMatricula.ATIVA)).thenReturn(ativasDoAluno);
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(inv -> inv.getArgument(0));
        when(disciplinaRepository.save(any(Disciplina.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Disciplina disciplinaComInscritos(String id, long inscritos) {
        Disciplina disciplina = disciplina(id, curso, 4);
        disciplina.atualizarInscritos(inscritos);
        when(disciplinaRepository.findById(id)).thenReturn(Optional.of(disciplina));
        when(matriculaRepository.countByDisciplinaAndStatus(disciplina, StatusMatricula.ATIVA)).thenReturn(inscritos);
        return disciplina;
    }

    private void jaMatriculadoEm(int quantidade, TipoMatricula tipo) {
        for (int i = 0; i < quantidade; i++) {
            Disciplina outra = disciplina(tipo.name().toLowerCase() + i, curso, 4);
            ativasDoAluno.add(matricula("m-" + tipo + i, aluno, outra, tipo));
        }
    }

    @Nested
    @DisplayName("Matricular")
    class Matricular {

        @Test
        @DisplayName("Matricula o aluno em disciplina obrigatória com vagas e atualiza os inscritos")
        void matriculaComSucesso() {
            Disciplina disciplina = disciplinaComInscritos("es101", 10);

            Matricula matricula = service.matricular(aluno, new MatriculaRequest("es101", TipoMatricula.OBRIGATORIA));

            assertThat(matricula.getStatus()).isEqualTo(StatusMatricula.ATIVA);
            assertThat(matricula.getTipo()).isEqualTo(TipoMatricula.OBRIGATORIA);
            assertThat(matricula.getSemestre()).isEqualTo(SEMESTRE);
            assertThat(disciplina.getInscritos()).isEqualTo(11);
            verify(matriculaRepository).save(any(Matricula.class));
            verify(disciplinaRepository).save(disciplina);
        }

        @Test
        @DisplayName("Bloqueia a quinta disciplina obrigatória")
        void bloqueiaQuintaObrigatoria() {
            disciplinaComInscritos("es101", 0);
            jaMatriculadoEm(4, TipoMatricula.OBRIGATORIA);

            assertThatThrownBy(() -> service.matricular(aluno, new MatriculaRequest("es101", TipoMatricula.OBRIGATORIA)))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("no máximo 4 disciplinas obrigatórias");
            verify(matriculaRepository, never()).save(any(Matricula.class));
        }

        @Test
        @DisplayName("Permite optativa quando as 4 obrigatórias já foram preenchidas")
        void permiteOptativaComObrigatoriasCompletas() {
            disciplinaComInscritos("es107", 5);
            jaMatriculadoEm(4, TipoMatricula.OBRIGATORIA);

            Matricula matricula = service.matricular(aluno, new MatriculaRequest("es107", TipoMatricula.OPTATIVA));

            assertThat(matricula.getTipo()).isEqualTo(TipoMatricula.OPTATIVA);
        }

        @Test
        @DisplayName("Bloqueia a terceira disciplina optativa")
        void bloqueiaTerceiraOptativa() {
            disciplinaComInscritos("es109", 0);
            jaMatriculadoEm(2, TipoMatricula.OPTATIVA);

            assertThatThrownBy(() -> service.matricular(aluno, new MatriculaRequest("es109", TipoMatricula.OPTATIVA)))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("no máximo 2 disciplinas optativas");
        }

        @Test
        @DisplayName("Bloqueia matrícula repetida na mesma disciplina")
        void bloqueiaMatriculaDuplicada() {
            Disciplina disciplina = disciplinaComInscritos("es101", 3);
            ativasDoAluno.add(matricula("m1", aluno, disciplina, TipoMatricula.OBRIGATORIA));

            assertThatThrownBy(() -> service.matricular(aluno, new MatriculaRequest("es101", TipoMatricula.OPTATIVA)))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("já está matriculado");
        }

        @Test
        @DisplayName("Bloqueia matrícula quando não há período aberto")
        void bloqueiaSemPeriodoAberto() {
            disciplinaComInscritos("es101", 0);
            when(periodoRepository.findFirstByAbertoTrue()).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.matricular(aluno, new MatriculaRequest("es101", TipoMatricula.OBRIGATORIA)))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessage("Não há período de matrícula aberto no momento");
        }

        @Test
        @DisplayName("Bloqueia matrícula depois da data de término do período")
        void bloqueiaAposDataDeTermino() {
            disciplinaComInscritos("es101", 0);
            PeriodoMatricula vencido = new PeriodoMatricula(SEMESTRE, LocalDate.now().minusDays(20), LocalDate.now().minusDays(1));
            when(periodoRepository.findFirstByAbertoTrue()).thenReturn(Optional.of(vencido));

            assertThatThrownBy(() -> service.matricular(aluno, new MatriculaRequest("es101", TipoMatricula.OBRIGATORIA)))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("terminou em");
        }

        @Test
        @DisplayName("Bloqueia matrícula em disciplina com as 60 vagas preenchidas")
        void bloqueiaDisciplinaLotada() {
            Disciplina disciplina = disciplinaComInscritos("es101", 60);

            assertThatThrownBy(() -> service.matricular(aluno, new MatriculaRequest("es101", TipoMatricula.OBRIGATORIA)))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("60 vagas já foram preenchidas");
            assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.ENCERRADA);
            verify(matriculaRepository, never()).save(any(Matricula.class));
        }

        @Test
        @DisplayName("Encerra as inscrições da disciplina quando o 60º aluno se matricula")
        void encerraInscricoesNoSexagesimoAluno() {
            Disciplina disciplina = disciplinaComInscritos("es101", 59);

            service.matricular(aluno, new MatriculaRequest("es101", TipoMatricula.OBRIGATORIA));

            assertThat(disciplina.getInscritos()).isEqualTo(60);
            assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.ENCERRADA);
        }

        @Test
        @DisplayName("Bloqueia disciplina ofertada em outro semestre")
        void bloqueiaOutroSemestre() {
            Disciplina disciplina = disciplinaComInscritos("es201", 0);
            disciplina.setSemestre("2027/2");

            assertThatThrownBy(() -> service.matricular(aluno, new MatriculaRequest("es201", TipoMatricula.OBRIGATORIA)))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("não é ofertada no semestre " + SEMESTRE);
        }

        @Test
        @DisplayName("Bloqueia disciplina de outro curso")
        void bloqueiaOutroCurso() {
            Disciplina disciplina = disciplinaComInscritos("dir101", 0);
            disciplina.setCurso(curso("c2"));

            assertThatThrownBy(() -> service.matricular(aluno, new MatriculaRequest("dir101", TipoMatricula.OBRIGATORIA)))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("não pertence ao seu curso");
        }

        @Test
        @DisplayName("Apenas alunos podem se matricular")
        void bloqueiaQuemNaoEAluno() {
            disciplinaComInscritos("es101", 0);

            assertThatThrownBy(() -> service.matricular(professor("p1"), new MatriculaRequest("es101", TipoMatricula.OBRIGATORIA)))
                    .isInstanceOf(AcessoNegadoException.class);
        }
    }

    @Nested
    @DisplayName("Cancelar")
    class Cancelar {

        @Test
        @DisplayName("Cancela a matrícula durante o período e reabre a disciplina lotada")
        void cancelaEReabreDisciplina() {
            Disciplina disciplina = disciplinaComInscritos("es101", 60);
            Matricula matricula = matricula("m1", aluno, disciplina, TipoMatricula.OBRIGATORIA);
            when(matriculaRepository.findById("m1")).thenReturn(Optional.of(matricula));
            when(matriculaRepository.countByDisciplinaAndStatus(disciplina, StatusMatricula.ATIVA)).thenReturn(59L);

            Matricula cancelada = service.cancelar(aluno, "m1");

            assertThat(cancelada.getStatus()).isEqualTo(StatusMatricula.CANCELADA);
            assertThat(cancelada.getDataCancelamento()).isNotNull();
            assertThat(disciplina.getInscritos()).isEqualTo(59);
            assertThat(disciplina.getStatus()).isEqualTo(StatusDisciplina.ABERTA);
        }

        @Test
        @DisplayName("Bloqueia cancelamento fora do período de matrícula")
        void bloqueiaForaDoPeriodo() {
            Disciplina disciplina = disciplinaComInscritos("es101", 5);
            Matricula matricula = matricula("m1", aluno, disciplina, TipoMatricula.OBRIGATORIA);
            when(matriculaRepository.findById("m1")).thenReturn(Optional.of(matricula));
            when(periodoRepository.findFirstByAbertoTrue()).thenReturn(Optional.empty());

            assertThatThrownBy(() -> service.cancelar(aluno, "m1"))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessage("Não há período de matrícula aberto no momento");
            assertThat(matricula.isAtiva()).isTrue();
        }

        @Test
        @DisplayName("Bloqueia cancelamento de matrícula de outro aluno")
        void bloqueiaMatriculaDeOutroAluno() {
            Disciplina disciplina = disciplinaComInscritos("es101", 5);
            Matricula matricula = matricula("m1", aluno("a2", curso), disciplina, TipoMatricula.OBRIGATORIA);
            when(matriculaRepository.findById("m1")).thenReturn(Optional.of(matricula));

            assertThatThrownBy(() -> service.cancelar(aluno, "m1"))
                    .isInstanceOf(AcessoNegadoException.class)
                    .hasMessage("Esta matrícula pertence a outro aluno");
        }

        @Test
        @DisplayName("Bloqueia cancelamento de matrícula já cancelada")
        void bloqueiaMatriculaJaCancelada() {
            Disciplina disciplina = disciplinaComInscritos("es101", 5);
            Matricula matricula = matricula("m1", aluno, disciplina, TipoMatricula.OBRIGATORIA);
            matricula.cancelar();
            when(matriculaRepository.findById("m1")).thenReturn(Optional.of(matricula));

            assertThatThrownBy(() -> service.cancelar(aluno, "m1"))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessage("Esta matrícula já está cancelada");
        }
    }

    @Nested
    @DisplayName("Confirmar inscrição")
    class ConfirmarInscricao {

        @Test
        @DisplayName("Confirma a inscrição e notifica o sistema de cobranças")
        void confirmaENotificaCobrancas() {
            Disciplina d1 = disciplina("es101", curso, 4);
            Disciplina d2 = disciplina("es107", curso, 2);
            ativasDoAluno.add(matricula("m1", aluno, d1, TipoMatricula.OBRIGATORIA));
            ativasDoAluno.add(matricula("m2", aluno, d2, TipoMatricula.OPTATIVA));
            Cobranca gerada = new Cobranca(aluno, SEMESTRE);
            gerada.adicionarItem(d1, new BigDecimal("150.00"));
            gerada.adicionarItem(d2, new BigDecimal("150.00"));
            when(sistemaCobrancas.buscarVigente(aluno, SEMESTRE)).thenReturn(Optional.empty());
            when(sistemaCobrancas.notificarInscricao(eq(aluno), eq(SEMESTRE), anyList())).thenReturn(Optional.of(gerada));

            Cobranca cobranca = service.confirmarInscricao(aluno);

            assertThat(cobranca.getTotalCreditos()).isEqualTo(6);
            verify(sistemaCobrancas).notificarInscricao(aluno, SEMESTRE, ativasDoAluno);
        }

        @Test
        @DisplayName("Bloqueia confirmação sem nenhuma matrícula ativa")
        void bloqueiaSemMatriculas() {
            assertThatThrownBy(() -> service.confirmarInscricao(aluno))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("pelo menos uma disciplina");
            verify(sistemaCobrancas, never()).notificarInscricao(any(), any(), anyList());
        }

        @Test
        @DisplayName("Bloqueia nova confirmação quando não houve alterações")
        void bloqueiaConfirmacaoRepetida() {
            Disciplina d1 = disciplina("es101", curso, 4);
            ativasDoAluno.add(matricula("m1", aluno, d1, TipoMatricula.OBRIGATORIA));
            Cobranca vigente = new Cobranca(aluno, SEMESTRE);
            vigente.adicionarItem(d1, new BigDecimal("150.00"));
            when(sistemaCobrancas.buscarVigente(aluno, SEMESTRE)).thenReturn(Optional.of(vigente));

            assertThatThrownBy(() -> service.confirmarInscricao(aluno))
                    .isInstanceOf(RegraNegocioException.class)
                    .hasMessageContaining("já está confirmada");
            verify(sistemaCobrancas, never()).notificarInscricao(any(), any(), anyList());
        }
    }
}
