package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.InscricaoResponse;
import br.pucminas.matriculas.dto.MatriculaRequest;
import br.pucminas.matriculas.exception.AcessoNegadoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final PeriodoMatriculaService periodoService;
    private final SistemaCobrancas sistemaCobrancas;

    public List<Matricula> listarDoAluno(Usuario usuario) {
        return matriculaRepository.findByAlunoOrderByDataMatriculaDesc(exigirAluno(usuario));
    }

    public InscricaoResponse inscricao(Usuario usuario) {
        Aluno aluno = exigirAluno(usuario);
        Optional<PeriodoMatricula> atual = periodoService.atual();
        if (atual.isEmpty()) {
            return new InscricaoResponse(null, List.of(), 0, 0, TipoMatricula.OBRIGATORIA.getLimite(),
                    TipoMatricula.OPTATIVA.getLimite(), null, false);
        }
        PeriodoMatricula periodo = atual.get();
        List<Matricula> matriculas = matriculaRepository.findByAlunoAndSemestreOrderByDataMatriculaAsc(aluno, periodo.getSemestre());
        Cobranca cobranca = sistemaCobrancas.buscarVigente(aluno, periodo.getSemestre()).orElse(null);
        boolean confirmada = cobranca != null && cobranca.correspondeA(matriculas);
        return new InscricaoResponse(periodo, matriculas, contar(matriculas, TipoMatricula.OBRIGATORIA),
                contar(matriculas, TipoMatricula.OPTATIVA), TipoMatricula.OBRIGATORIA.getLimite(),
                TipoMatricula.OPTATIVA.getLimite(), cobranca, confirmada);
    }

    public Matricula matricular(Usuario usuario, MatriculaRequest req) {
        Aluno aluno = exigirAluno(usuario);
        PeriodoMatricula periodo = periodoService.exigirPeriodoAberto();
        Disciplina disciplina = disciplinaRepository.findById(req.disciplinaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
        String descricao = disciplina.getCodigo() + " - " + disciplina.getNome();
        if (!periodo.getSemestre().equals(disciplina.getSemestre())) {
            throw new RegraNegocioException("A disciplina " + descricao + " não é ofertada no semestre " + periodo.getSemestre());
        }
        if (aluno.getCurso() == null || disciplina.getCurso() == null
                || !aluno.getCurso().getId().equals(disciplina.getCurso().getId())) {
            throw new RegraNegocioException("A disciplina " + descricao + " não pertence ao seu curso");
        }
        List<Matricula> ativas = matriculaRepository.findByAlunoAndSemestreAndStatus(aluno, periodo.getSemestre(), StatusMatricula.ATIVA);
        if (ativas.stream().anyMatch(m -> m.getDisciplina().getId().equals(disciplina.getId()))) {
            throw new RegraNegocioException("Você já está matriculado na disciplina " + descricao);
        }
        TipoMatricula tipo = req.tipo();
        if (contar(ativas, tipo) >= tipo.getLimite()) {
            throw new RegraNegocioException("Limite atingido: é permitido se matricular em no máximo " + tipo.getLimite()
                    + " disciplinas " + tipo.getDescricaoPlural() + " por semestre");
        }
        long inscritos = matriculaRepository.countByDisciplinaAndStatus(disciplina, StatusMatricula.ATIVA);
        disciplina.atualizarInscritos(inscritos);
        if (!disciplina.aceitaInscricoes()) {
            disciplinaRepository.save(disciplina);
            throw new RegraNegocioException(disciplina.getStatus() == StatusDisciplina.ENCERRADA
                    ? "As inscrições da disciplina " + descricao + " estão encerradas: as " + disciplina.getVagas()
                    + " vagas já foram preenchidas"
                    : "A disciplina " + descricao + " não está aberta para inscrições");
        }
        Matricula matricula = matriculaRepository.save(new Matricula(aluno, disciplina, tipo));
        disciplina.atualizarInscritos(inscritos + 1);
        disciplinaRepository.save(disciplina);
        return matricula;
    }

    public Matricula cancelar(Usuario usuario, String id) {
        Aluno aluno = exigirAluno(usuario);
        Matricula matricula = matriculaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Matrícula não encontrada"));
        if (!matricula.getAluno().getId().equals(aluno.getId())) {
            throw new AcessoNegadoException("Esta matrícula pertence a outro aluno");
        }
        if (!matricula.isAtiva()) {
            throw new RegraNegocioException("Esta matrícula já está cancelada");
        }
        PeriodoMatricula periodo = periodoService.exigirPeriodoAberto();
        if (!periodo.getSemestre().equals(matricula.getSemestre())) {
            throw new RegraNegocioException("Só é possível cancelar matrículas do semestre " + periodo.getSemestre()
                    + ", que está em período de matrícula");
        }
        matricula.cancelar();
        Matricula cancelada = matriculaRepository.save(matricula);
        Disciplina disciplina = matricula.getDisciplina();
        disciplina.atualizarInscritos(matriculaRepository.countByDisciplinaAndStatus(disciplina, StatusMatricula.ATIVA));
        disciplinaRepository.save(disciplina);
        return cancelada;
    }

    public Cobranca confirmarInscricao(Usuario usuario) {
        Aluno aluno = exigirAluno(usuario);
        PeriodoMatricula periodo = periodoService.exigirPeriodoAberto();
        String semestre = periodo.getSemestre();
        List<Matricula> ativas = matriculaRepository.findByAlunoAndSemestreAndStatus(aluno, semestre, StatusMatricula.ATIVA);
        if (ativas.isEmpty()) {
            throw new RegraNegocioException("Você precisa estar matriculado em pelo menos uma disciplina para confirmar a inscrição");
        }
        Optional<Cobranca> vigente = sistemaCobrancas.buscarVigente(aluno, semestre);
        if (vigente.isPresent() && vigente.get().correspondeA(ativas)) {
            throw new RegraNegocioException("Sua inscrição em " + semestre + " já está confirmada e não houve alterações desde então");
        }
        return sistemaCobrancas.notificarInscricao(aluno, semestre, ativas)
                .orElseThrow(() -> new RegraNegocioException("Não foi possível notificar o sistema de cobranças"));
    }

    private Aluno exigirAluno(Usuario usuario) {
        if (usuario instanceof Aluno aluno) {
            return aluno;
        }
        throw new AcessoNegadoException("Apenas alunos podem realizar esta operação");
    }

    private long contar(List<Matricula> matriculas, TipoMatricula tipo) {
        return matriculas.stream().filter(Matricula::isAtiva).filter(m -> m.getTipo() == tipo).count();
    }
}
