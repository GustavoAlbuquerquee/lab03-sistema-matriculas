package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.exception.AcessoNegadoException;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final CursoService cursoService;
    private final ProfessorService professorService;
    private final PeriodoMatriculaService periodoService;

    public List<Disciplina> listar() {
        return disciplinaRepository.findAllByOrderBySemestreDescCodigoAsc();
    }

    public Disciplina buscar(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Disciplina não encontrada"));
    }

    public Disciplina criar(DisciplinaRequest req) {
        String codigo = req.codigo().trim().toUpperCase();
        if (disciplinaRepository.existsByCodigoAndSemestre(codigo, req.semestre())) {
            throw new RegraNegocioException("Já existe a disciplina " + codigo + " no semestre " + req.semestre());
        }
        validarSemestreNaoEncerrado(req.semestre());
        Disciplina disciplina = new Disciplina();
        preencher(disciplina, req, codigo);
        disciplina.atualizarInscritos(0);
        return disciplinaRepository.save(disciplina);
    }

    public Disciplina atualizar(String id, DisciplinaRequest req) {
        Disciplina disciplina = buscar(id);
        if (!disciplina.emPeriodoDeInscricao()) {
            String situacao = disciplina.getStatus() == StatusDisciplina.ATIVA ? "ativada" : "cancelada";
            throw new RegraNegocioException("A disciplina já foi " + situacao
                    + " no encerramento do período de matrícula e não pode ser alterada");
        }
        String codigo = req.codigo().trim().toUpperCase();
        boolean mudouSemestre = !req.semestre().equals(disciplina.getSemestre());
        boolean mudouChave = mudouSemestre || !codigo.equals(disciplina.getCodigo());
        if (mudouChave && disciplinaRepository.existsByCodigoAndSemestre(codigo, req.semestre())) {
            throw new RegraNegocioException("Já existe a disciplina " + codigo + " no semestre " + req.semestre());
        }
        if (mudouSemestre) {
            if (disciplina.getInscritos() > 0) {
                throw new RegraNegocioException("Não é possível alterar o semestre de uma disciplina com alunos inscritos");
            }
            validarSemestreNaoEncerrado(req.semestre());
        }
        if (vagas(req) < disciplina.getInscritos()) {
            throw new RegraNegocioException("O número de vagas não pode ser menor que o de alunos inscritos ("
                    + disciplina.getInscritos() + ")");
        }
        preencher(disciplina, req, codigo);
        disciplina.atualizarInscritos(disciplina.getInscritos());
        return disciplinaRepository.save(disciplina);
    }

    public void excluir(String id) {
        Disciplina disciplina = buscar(id);
        if (matriculaRepository.existsByDisciplina(disciplina)) {
            throw new RegraNegocioException("A disciplina possui matrículas registradas e não pode ser excluída");
        }
        disciplinaRepository.delete(disciplina);
    }

    public List<Disciplina> ofertadas(Usuario usuario) {
        if (!(usuario instanceof Aluno aluno)) {
            throw new AcessoNegadoException("Apenas alunos consultam as disciplinas ofertadas");
        }
        return periodoService.atual()
                .map(p -> disciplinaRepository.findByCursoAndSemestreOrderByCodigoAsc(aluno.getCurso(), p.getSemestre()))
                .orElseGet(List::of);
    }

    public List<Disciplina> doProfessor(Usuario usuario) {
        if (!(usuario instanceof Professor professor)) {
            throw new AcessoNegadoException("Apenas professores consultam as próprias disciplinas");
        }
        return disciplinaRepository.findByProfessorOrderBySemestreDescCodigoAsc(professor);
    }

    public List<Matricula> alunosMatriculados(String id, Usuario usuario) {
        Disciplina disciplina = buscar(id);
        if (usuario instanceof Aluno) {
            throw new AcessoNegadoException("Alunos não podem consultar a lista de matriculados");
        }
        if (usuario instanceof Professor
                && (disciplina.getProfessor() == null || !disciplina.getProfessor().getId().equals(usuario.getId()))) {
            throw new AcessoNegadoException("Você só pode consultar os alunos das suas disciplinas");
        }
        return matriculaRepository.findByDisciplinaAndStatusNot(disciplina, StatusMatricula.CANCELADA).stream()
                .sorted(Comparator.comparing(m -> m.getAluno().getNome(), String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private void validarSemestreNaoEncerrado(String semestre) {
        periodoService.buscarPorSemestre(semestre)
                .filter(periodo -> !periodo.isAberto())
                .ifPresent(periodo -> {
                    throw new RegraNegocioException("O período de matrícula de " + semestre
                            + " já foi encerrado; não é possível ofertar disciplinas nesse semestre");
                });
    }

    private int vagas(DisciplinaRequest req) {
        return req.vagas() != null ? req.vagas() : Disciplina.MAXIMO_ALUNOS;
    }

    private void preencher(Disciplina disciplina, DisciplinaRequest req, String codigo) {
        disciplina.setCodigo(codigo);
        disciplina.setNome(req.nome().trim());
        disciplina.setCreditos(req.creditos());
        disciplina.setSemestre(req.semestre());
        disciplina.setVagas(vagas(req));
        disciplina.setCurso(cursoService.buscar(req.cursoId()));
        disciplina.setProfessor(professorService.buscar(req.professorId()));
    }
}
