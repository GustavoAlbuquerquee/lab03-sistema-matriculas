package br.pucminas.matriculas.service;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.StatusCobranca;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.CobrancaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static br.pucminas.matriculas.TestData.SEMESTRE;
import static br.pucminas.matriculas.TestData.aluno;
import static br.pucminas.matriculas.TestData.curso;
import static br.pucminas.matriculas.TestData.disciplina;
import static br.pucminas.matriculas.TestData.matricula;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class CobrancaServiceTest {

    @Mock
    private CobrancaRepository cobrancaRepository;

    private CobrancaService service;
    private Aluno aluno;
    private Disciplina obrigatoria;
    private Disciplina optativa;

    @BeforeEach
    void setUp() {
        service = new CobrancaService(cobrancaRepository, new BigDecimal("150.00"));
        Curso curso = curso("c1");
        aluno = aluno("a1", curso);
        obrigatoria = disciplina("es101", curso, 4);
        optativa = disciplina("es107", curso, 2);
        when(cobrancaRepository.save(any(Cobranca.class))).thenAnswer(inv -> inv.getArgument(0));
        when(cobrancaRepository.findByAlunoAndSemestreAndStatus(aluno, SEMESTRE, StatusCobranca.EMITIDA)).thenReturn(List.of());
    }

    @Test
    @DisplayName("Gera a cobrança do semestre com os créditos das disciplinas matriculadas")
    void geraCobrancaPorCredito() {
        List<Matricula> matriculas = List.of(
                matricula("m1", aluno, obrigatoria, TipoMatricula.OBRIGATORIA),
                matricula("m2", aluno, optativa, TipoMatricula.OPTATIVA));

        Optional<Cobranca> cobranca = service.notificarInscricao(aluno, SEMESTRE, matriculas);

        assertThat(cobranca).isPresent();
        assertThat(cobranca.get().getItens()).hasSize(2);
        assertThat(cobranca.get().getTotalCreditos()).isEqualTo(6);
        assertThat(cobranca.get().getValorTotal()).isEqualByComparingTo("900.00");
        assertThat(cobranca.get().getStatus()).isEqualTo(StatusCobranca.EMITIDA);
    }

    @Test
    @DisplayName("Ignora matrículas canceladas ao calcular a cobrança")
    void ignoraMatriculasCanceladas() {
        Matricula cancelada = matricula("m2", aluno, optativa, TipoMatricula.OPTATIVA);
        cancelada.cancelar();

        Optional<Cobranca> cobranca = service.notificarInscricao(aluno, SEMESTRE,
                List.of(matricula("m1", aluno, obrigatoria, TipoMatricula.OBRIGATORIA), cancelada));

        assertThat(cobranca.get().getTotalCreditos()).isEqualTo(4);
        assertThat(cobranca.get().getValorTotal()).isEqualByComparingTo("600.00");
    }

    @Test
    @DisplayName("Uma nova notificação substitui a cobrança anterior do semestre")
    void substituiCobrancaAnterior() {
        Cobranca anterior = new Cobranca(aluno, SEMESTRE);
        anterior.adicionarItem(obrigatoria, new BigDecimal("150.00"));
        when(cobrancaRepository.findByAlunoAndSemestreAndStatus(aluno, SEMESTRE, StatusCobranca.EMITIDA)).thenReturn(List.of(anterior));

        service.notificarInscricao(aluno, SEMESTRE, List.of(
                matricula("m1", aluno, obrigatoria, TipoMatricula.OBRIGATORIA),
                matricula("m2", aluno, optativa, TipoMatricula.OPTATIVA)));

        assertThat(anterior.getStatus()).isEqualTo(StatusCobranca.SUBSTITUIDA);
    }

    @Test
    @DisplayName("Sem matrículas ativas, a cobrança anterior é cancelada e nenhuma nova é gerada")
    void cancelaCobrancaSemMatriculas() {
        Cobranca anterior = new Cobranca(aluno, SEMESTRE);
        anterior.adicionarItem(obrigatoria, new BigDecimal("150.00"));
        when(cobrancaRepository.findByAlunoAndSemestreAndStatus(aluno, SEMESTRE, StatusCobranca.EMITIDA)).thenReturn(List.of(anterior));

        Optional<Cobranca> cobranca = service.notificarInscricao(aluno, SEMESTRE, List.of());

        assertThat(cobranca).isEmpty();
        assertThat(anterior.getStatus()).isEqualTo(StatusCobranca.CANCELADA);
    }
}
