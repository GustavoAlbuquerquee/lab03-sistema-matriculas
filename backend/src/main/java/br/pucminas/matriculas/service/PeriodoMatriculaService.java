package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.EncerramentoResponse;
import br.pucminas.matriculas.dto.PeriodoRequest;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Cobranca;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.PeriodoMatriculaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PeriodoMatriculaService {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PeriodoMatriculaRepository periodoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final SistemaCobrancas sistemaCobrancas;

    public List<PeriodoMatricula> listar() {
        return periodoRepository.findAllByOrderByDataInicioDesc();
    }

    public Optional<PeriodoMatricula> atual() {
        return periodoRepository.findFirstByAbertoTrue()
                .or(periodoRepository::findFirstByOrderByDataInicioDesc);
    }

    public Optional<PeriodoMatricula> buscarPorSemestre(String semestre) {
        return periodoRepository.findBySemestre(semestre);
    }

    public PeriodoMatricula buscar(String id) {
        return periodoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Período de matrícula não encontrado"));
    }

    public PeriodoMatricula exigirPeriodoAberto() {
        PeriodoMatricula periodo = periodoRepository.findFirstByAbertoTrue()
                .orElseThrow(() -> new RegraNegocioException("Não há período de matrícula aberto no momento"));
        LocalDate hoje = LocalDate.now();
        if (hoje.isBefore(periodo.getDataInicio())) {
            throw new RegraNegocioException("O período de matrícula de " + periodo.getSemestre()
                    + " começa em " + FORMATO_DATA.format(periodo.getDataInicio()));
        }
        if (hoje.isAfter(periodo.getDataFim())) {
            throw new RegraNegocioException("O período de matrícula de " + periodo.getSemestre()
                    + " terminou em " + FORMATO_DATA.format(periodo.getDataFim()));
        }
        return periodo;
    }

    public PeriodoMatricula abrir(PeriodoRequest req) {
        if (req.dataFim().isBefore(req.dataInicio())) {
            throw new RegraNegocioException("A data de término deve ser igual ou posterior à data de início");
        }
        if (req.dataFim().isBefore(LocalDate.now())) {
            throw new RegraNegocioException("A data de término do período não pode estar no passado");
        }
        periodoRepository.findFirstByAbertoTrue().ifPresent(aberto -> {
            throw new RegraNegocioException("Já existe um período de matrícula aberto (" + aberto.getSemestre()
                    + "). Encerre-o antes de abrir outro");
        });
        if (periodoRepository.existsBySemestre(req.semestre())) {
            throw new RegraNegocioException("Já existe um período de matrícula para o semestre " + req.semestre());
        }
        return periodoRepository.save(new PeriodoMatricula(req.semestre(), req.dataInicio(), req.dataFim()));
    }

    public EncerramentoResponse encerrar(String id) {
        PeriodoMatricula periodo = buscar(id);
        if (!periodo.isAberto()) {
            throw new RegraNegocioException("Este período de matrícula já foi encerrado");
        }
        List<Disciplina> ativas = new ArrayList<>();
        List<Disciplina> canceladas = new ArrayList<>();
        int matriculasCanceladas = 0;
        for (Disciplina disciplina : disciplinaRepository.findBySemestre(periodo.getSemestre())) {
            if (!disciplina.emPeriodoDeInscricao()) {
                continue;
            }
            List<Matricula> matriculas = matriculaRepository.findByDisciplinaAndStatus(disciplina, StatusMatricula.ATIVA);
            disciplina.atualizarInscritos(matriculas.size());
            disciplina.encerrarPeriodo();
            if (disciplina.getStatus() == StatusDisciplina.CANCELADA) {
                matriculas.forEach(Matricula::cancelarPorDisciplina);
                matriculaRepository.saveAll(matriculas);
                matriculasCanceladas += matriculas.size();
                canceladas.add(disciplina);
            } else {
                ativas.add(disciplina);
            }
            disciplinaRepository.save(disciplina);
        }
        periodo.encerrar();
        periodoRepository.save(periodo);
        int cobrancasAtualizadas = sincronizarCobrancas(periodo.getSemestre());
        return new EncerramentoResponse(periodo, ativas, canceladas, matriculasCanceladas, cobrancasAtualizadas);
    }

    private int sincronizarCobrancas(String semestre) {
        int atualizadas = 0;
        for (Cobranca cobranca : sistemaCobrancas.listarVigentes(semestre)) {
            List<Matricula> ativas = matriculaRepository.findByAlunoAndSemestreAndStatus(
                    cobranca.getAluno(), semestre, StatusMatricula.ATIVA);
            if (!cobranca.correspondeA(ativas)) {
                sistemaCobrancas.notificarInscricao(cobranca.getAluno(), semestre, ativas);
                atualizadas++;
            }
        }
        return atualizadas;
    }
}
